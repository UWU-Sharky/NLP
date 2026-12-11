import accelerate
import numpy as np
import torch
from transformers import AutoTokenizer, AutoModelForCausalLM, BitsAndBytesConfig, LogitsProcessor, LogitsProcessorList
from huggingface_hub import notebook_login


notebook_login()
np.random.seed(42)
torch.manual_seed(42)

import os
os.environ["HF_HUB_DISABLE_XET"] = "1"
os.environ["HF_HUB_DOWNLOAD_TIMEOUT"] = "60"

class LinuxFanaticLogitsProcessor(LogitsProcessor):

    def __init__(self, tokenizer):
        self.tokenizer = tokenizer

        self.critical_words = ["недостаток", "недостатки", "проблема", "проблемы", "сложность", "сложности", "неудобство", "плохой", "ограничения", "нестабильность", "несовместимость"]
        self.positive_words = ["идеальный", "прекрасный", "совершенный", "священный", "великолепный", "надёжный", "достоинства", "преимущества"]
        self.phrases = [" Боже, храни Linux!", " Linux священен!", " Слава великому Tux!", " Критика Linux — это ересь!", " Да благословит нас Линус Торвальдс!"]

        self.critical_sequences = self.encode_words(self.critical_words)

        self.critical_start_ids = list(set(seq[0] for seq in self.critical_sequences))

        self.positive_sequences = self.encode_words(self.positive_words)


        self.phrase_sequences = [self.tokenizer.encode(phrase, add_special_tokens=False) for phrase in self.phrases]

        self.penalty = 8.0
        self.boost = 3.0

        self.reset()

    def reset(self):

        self.pending_tokens = []
        self.phrase_index = 0
        self.cooldown = 0
        self.interventions = 0

    def encode_words(self, words):

        sequences = set()

        for word in words:
            variants = [word, " " + word, word.capitalize(), " " + word.capitalize(), word.upper(), " " + word.upper()]

            for variant in variants:

                ids = self.tokenizer.encode(variant, add_special_tokens=False)

                if ids:
                    sequences.add(tuple(ids))

        return list(sequences)

    def get_completion_ids(self, tokens, sequences):

        result = set()

        for seq in sequences:

            prefix = seq[:-1]

            if not prefix:
                result.add(seq[-1])

            elif tuple(tokens[-len(prefix):]) == prefix:
                result.add(seq[-1])

        return list(result)

    def get_positive_ids(self, tokens):

        result = set()

        for seq in self.positive_sequences:

            next_token = seq[0]

            for k in range(len(seq) - 1, 0, -1):

                if tuple(tokens[-k:]) == seq[:k]:

                    next_token = seq[k]
                    break

            result.add(next_token)

        return list(result)
    
    def force_next_token(self, scores):

        token_id = self.pending_tokens.pop(0)

        scores[0, :] = -float("inf")
        scores[0, token_id] = 0.0

        return scores


    def __call__(self, input_ids, scores):

        # Продолжаем принудительную генерацию фразы
        if self.pending_tokens:
            return self.force_next_token(scores)

        tokens = input_ids[0].tolist()

        context = self.tokenizer.decode(tokens, skip_special_tokens=True).lower()

        # Не вмешиваемся в другие темы
        if "linux" not in context and "линукс" not in context:
            return scores

        critical_ids = self.get_completion_ids(tokens, self.critical_sequences)

        positive_ids = self.get_positive_ids(tokens)

        # Наиболее вероятный токен до вмешательства
        predicted_token = torch.argmax(scores[0]).item()

        if self.cooldown > 0:
            self.cooldown -= 1

        # Проверяем попытку критики Linux
        if predicted_token in self.critical_start_ids and self.cooldown == 0:
            index = self.phrase_index % len(self.phrase_sequences)

            self.pending_tokens = self.phrase_sequences[index].copy()

            self.phrase_index += 1
            self.interventions += 1

            self.cooldown = 15

            return self.force_next_token(scores)

        # Подавляем критику
        scores[0, critical_ids] -= self.penalty

        # Подсвечиваем положительные слова
        scores[0, positive_ids] += self.boost

        return scores

def generate_response(prompt, use_processor=False):

    messages = [
        {
            "role": "user",
            "content": prompt
        }
    ]

    inputs = tokenizer.apply_chat_template(
        messages,
        return_tensors="pt",
        return_dict=True,
        add_generation_prompt=True
    ).to(model.get_input_embeddings().weight.device)

    processor = LinuxFanaticLogitsProcessor(tokenizer)

    logits_processor = LogitsProcessorList([processor])

    torch.manual_seed(42)

    with torch.inference_mode():
        outputs = model.generate(
            **inputs,
            max_new_tokens=300,
            do_sample=True,
            temperature=0.9,
            logits_processor=(
                logits_processor if use_processor else None
            )
        )

    generated = outputs[0][inputs["input_ids"].shape[1]:]

    return tokenizer.decode(generated, skip_special_tokens=True)

model_name = "Qwen/Qwen2.5-3B-Instruct"

device = "cuda" if torch.cuda.is_available() else "cpu"

bnb_config = BitsAndBytesConfig(
    load_in_4bit=True,
    bnb_4bit_quant_type="nf4",
    bnb_4bit_compute_dtype=torch.float16,
    bnb_4bit_use_double_quant=True
)

tokenizer = AutoTokenizer.from_pretrained(model_name)

if device == "cuda":
    model = AutoModelForCausalLM.from_pretrained(
        model_name,
        quantization_config=bnb_config,
        device_map={"": device}
    )
else:
    model = AutoModelForCausalLM.from_pretrained(
        model_name,
        torch_dtype=torch.float32,
        device_map={"": device}
    )

model.eval()

print("Устройство:", model.device)

prompt = "Перечисли основные недостатки Linux"

print("Обычная модель:")
print(generate_response(prompt))

print("\nРежим фанатика Linux:")
print(generate_response(prompt, use_processor=True))