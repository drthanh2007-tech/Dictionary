#!/usr/bin/env python3
"""
Chuyển đổi tệp JSONL từ điển mở Wiktionary tải tại https://kaikki.org/dictionary/rawdata.html
(ví dụ gói Vietnamese Wiktionary `viwiktionary` hoặc English Wiktionary có bản dịch tiếng Việt)
sang định dạng `app/src/main/assets/dictionary_seed.json` của LexiMemo.

Cách dùng:
    python3 scripts/convert_kaikki_wiktionary.py input_kaikki.jsonl app/src/main/assets/dictionary_seed.json --limit 20000
"""

import argparse
import json
from pathlib import Path

POS_MAP = {
    "noun": "Danh từ",
    "verb": "Động từ",
    "adj": "Tính từ",
    "adv": "Trạng từ",
    "prep": "Giới từ",
    "conj": "Liên từ",
    "pron": "Đại từ",
    "intj": "Thán từ"
}


def convert(input_path: Path, output_path: Path, limit: int):
    merged = {}
    with input_path.open("r", encoding="utf-8") as f:
        for line in f:
            if not line.strip():
                continue
            item = json.loads(line)
            if item.get("lang_code") != "en":
                continue
            word = (item.get("word") or "").strip()
            if not word or " " in word or len(word) > 28:
                continue
            key = word.lower()
            if key not in merged and len(merged) >= limit:
                continue

            ipa = ""
            for s in item.get("sounds", []):
                if s.get("ipa"):
                    ipa = s["ipa"]
                    break

            pos_vi = POS_MAP.get(item.get("pos", ""), item.get("pos", "Từ vựng"))
            senses = []
            for s in item.get("senses", [])[:3]:
                glosses = s.get("glosses") or []
                if not glosses:
                    continue
                examples = []
                for ex in s.get("examples", [])[:2]:
                    text = ex.get("text", "")
                    if text:
                        examples.append({"en": text, "vi": ex.get("translation", "")})
                senses.append({
                    "pos": pos_vi,
                    "vietnameseMeaning": glosses[0],
                    "englishGloss": glosses[1] if len(glosses) > 1 else "",
                    "nuanceNote": "",
                    "examples": examples
                })

            if not senses:
                continue

            if key not in merged:
                merged[key] = {
                    "word": word,
                    "ipaUk": ipa or "/.../",
                    "ipaUs": ipa or "/.../",
                    "cefr": "Mở rộng",
                    "topic": "Tổng quát",
                    "illustrationKey": "book",
                    "wordFamily": [],
                    "synonyms": [],
                    "senses": senses,
                    "collocations": []
                }
            else:
                merged[key]["senses"].extend(senses)

    out = sorted(merged.values(), key=lambda x: x["word"].lower())
    output_path.parent.mkdir(parents=True, exist_ok=True)
    with output_path.open("w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, indent=2)
    print(f"Đã xuất {len(out)} mục từ vào {output_path}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("input_jsonl", type=Path)
    parser.add_argument("output_json", type=Path)
    parser.add_argument("--limit", type=int, default=15000)
    args = parser.parse_args()
    convert(args.input_jsonl, args.output_json, args.limit)
