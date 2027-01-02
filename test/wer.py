"""Score local raw Whisper output. No downloads, network requests or transcripts printed."""
import argparse
import array
import json
from pathlib import Path
import re
import sys


def words(text):
    return re.findall(r"\w+", re.sub("[\u064b-\u065f]", "", text.lower()))


def edits(ref, hyp):
    previous = list(range(len(hyp) + 1))
    for x in ref:
        row = [previous[0] + 1]
        for j, y in enumerate(hyp):
            row.append(min(row[-1] + 1, previous[j + 1] + 1, previous[j] + (x != y)))
        previous = row
    return previous[-1]


def score(folder, slug, manifest):
    import sherpa_onnx

    recognizer = sherpa_onnx.OfflineRecognizer.from_whisper(
        str(folder / f"{slug}-encoder.int8.onnx"),
        str(folder / f"{slug}-decoder.int8.onnx"),
        str(folder / f"{slug}-tokens.txt"),
        language="ur", task="transcribe", num_threads=4,
    )
    count = errors = total = 0
    for entry in json.loads(manifest.read_text(encoding="utf-8-sig")):
        ref = words(entry["ref"])
        pcm = array.array("f", (manifest.parent / entry["pcm"]).read_bytes())
        if sys.byteorder != "little":
            pcm.byteswap()
        if not ref or not 0 < len(pcm) <= 25 * 16000:
            raise ValueError("Provide nonempty references and clips up to 25 seconds")
        samples = [max(-32768, min(32767, round(v * 32768))) / 32768 for v in pcm]
        stream = recognizer.create_stream()
        stream.accept_waveform(16000, samples + [0.0] * 24000)
        recognizer.decode_stream(stream)
        errors += edits(ref, words(stream.result.text))
        total += len(ref)
        count += 1
    if not total:
        raise ValueError("No clips")
    print(f"{slug} · {count} clips · {errors}/{total} edits · WER {100*errors/total:.1f}%")


if __name__ == "__main__":
    assert edits(words("کِتاب۔"), words("کتاب")) == 0
    assert edits(["a", "b"], ["b"]) == 1
    assert edits(["a"], ["x", "y"]) == 2
    assert edits(["a", "b"], ["a", "z", "b"]) == 1
    if len(sys.argv) > 1:
        parser = argparse.ArgumentParser()
        parser.add_argument("folder", type=Path)
        parser.add_argument("slug")
        parser.add_argument("manifest", type=Path)
        score(**vars(parser.parse_args()))
    else:
        print("Urdu normalization and word edit checks passed")
