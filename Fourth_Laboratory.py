import re
import pymorphy3
import numpy as np
import torch
from transformers import AutoTokenizer, AutoModelForCausalLM, pipeline

np.random.seed(42)
torch.manual_seed(42)

tokenizer = AutoTokenizer.from_pretrained("ai-forever/rugpt3large_based_on_gpt2")
model = AutoModelForCausalLM.from_pretrained("ai-forever/rugpt3large_based_on_gpt2", device_map="auto")

morph = pymorphy3.MorphAnalyzer()

def check_words_in_order(word1, word2, text):
    tokens = re.findall(r'[а-яё]+', text.lower())

    lemmas = [
        morph.parse(token)[0].normal_form
        for token in tokens
    ]

    try:
        index1 = lemmas.index(word1)
        index2 = lemmas.index(word2)

        return index1 < index2

    except ValueError:
        return False

def inspect_words(text, w1, w2):
    tokens = re.findall(r"[а-яё]+", text.lower())
    lemmas = [morph.parse(token)[0].normal_form for token in tokens]

    has_w1_exact = w1 in tokens
    has_w2_exact = w2 in tokens
    has_w1_lemma = w1 in lemmas
    has_w2_lemma = w2 in lemmas

    order_exact = False
    if has_w1_exact and has_w2_exact:
        order_exact = tokens.index(w1) < tokens.index(w2)

    order_lemma = check_words_in_order(w1, w2, text)

    return {
        "w1_exact": has_w1_exact,
        "w2_exact": has_w2_exact,
        "w1_lemma": has_w1_lemma,
        "w2_lemma": has_w2_lemma,
        "order_exact": order_exact,
        "order_lemma": order_lemma,
    }

word1 = "воспользоваться"
word2 = "посетить"

prompt = "Чтобы не тратить время на поиски и ориентироваться без спешки, путешественникам заранее оставляют полезные советы и карты. Ими можно"

input_ids = tokenizer.encode(prompt, return_tensors="pt").to(model.device)

found = False

for attempt in range(15):
    output_ids = model.generate(
        input_ids,
        max_new_tokens=100,
        num_beams=1,
        do_sample=True,
        temperature=0.9,
        top_k=50,
        top_p=0.95,
        repetition_penalty=1.1,
        no_repeat_ngram_size=2,
    )

    generated_text = tokenizer.decode(output_ids[0][input_ids.shape[-1]:], skip_special_tokens=True)

    info = inspect_words(generated_text, word1, word2)

    if info["w1_exact"] and info["w2_exact"] and info["order_exact"]:
        print(f"УСПЕХ на попытке {attempt + 1}!")
        print(generated_text)
        found = True
        break

    preview = generated_text.strip().replace("\n", " ")[:160]
    print(
        f"Поп.{attempt + 1:02d} | "
        f"w1(ex={int(info['w1_exact'])}, lem={int(info['w1_lemma'])}) | "
        f"w2(ex={int(info['w2_exact'])}, lem={int(info['w2_lemma'])}) | "
        f"ord_ex={int(info['order_exact'])} | {preview}"
    )

if not found:
    print("Не удалось получить оба слова в точной словоформе и нужном порядке.")