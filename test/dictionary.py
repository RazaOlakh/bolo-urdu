"""Exercise the Android dictionary SQL contract using a temporary SQLite file."""
from contextlib import closing
from pathlib import Path
import re
import sqlite3
import tempfile

source = (Path(__file__).resolve().parents[1] / "src/Lexicon.java").read_text(encoding="utf-8")
assert "Mix.DEFAULTS" not in source and 'getString("list","")' in source
assert "DEFAULTS" not in (Path(__file__).resolve().parents[1] / "src/Mix.java").read_text(encoding="utf-8")
schema = re.search(r'db.execSQL\("(CREATE TABLE words [^"]+)"', source)[1]
select = re.search(r'rawQuery\("([^"]+)"', source)[1]

with tempfile.TemporaryDirectory() as work:
    path = Path(work) / "words.db"
    db = sqlite3.connect(path)
    db.execute(schema)
    insert = "INSERT INTO words(spoken,written) VALUES(?,?)"
    try:
        with db:
            db.execute(insert, ("کارفور", "Carrefour"))
            db.execute(insert, ("کارفور", "duplicate"))
    except sqlite3.IntegrityError:
        pass
    assert not db.execute(select).fetchall()
    with db:
        db.execute(insert, ("کارفور", "Carrefour"))
        db.execute(insert, ("سامسنگ", "Samsung"))
        db.execute(insert, ("O'Brien", "2=2"))
    try:
        with db:
            db.execute("UPDATE words SET spoken=? WHERE spoken=?", ("کارفور", "سامسنگ"))
    except sqlite3.IntegrityError:
        pass
    assert dict(db.execute(select))["سامسنگ"] == "Samsung"
    with db:
        db.execute("UPDATE words SET spoken=?,written=? WHERE spoken=?",
                   ("سیم سنگ", "Samsung Galaxy", "سامسنگ"))
        db.execute("DELETE FROM words WHERE spoken=?", ("کارفور",))
    db.close()
    db = sqlite3.connect(path)
    assert db.execute(select).fetchall() == [("O'Brien", "2=2"), ("سیم سنگ", "Samsung Galaxy")]
    db.close()
    def sql(prefix):
        return next(q for q in re.findall(r'(?:execSQL|rawQuery)\("([^"]+)"', source) if q.startswith(prefix))

    for name in ("words.db", "fresh.db"):
        with closing(sqlite3.connect(Path(work) / name)) as db, db:
            if name == "fresh.db":
                db.execute(schema)
            db.execute(sql("CREATE TABLE archived"))
            db.execute(sql("CREATE TABLE history"))
            history = sql("SELECT body")
            assert not db.execute(history).fetchall()
            if name == "fresh.db":
                assert not db.execute(select).fetchall()
                continue
            db.executemany("INSERT INTO archived VALUES (?,?)", [("O'Brien", "old"), ("test", "original")])
            db.execute(sql("INSERT OR IGNORE"))
            db.execute(sql("DELETE FROM archived"))
            assert dict(db.execute(select))["O'Brien"] == "2=2"
            assert dict(db.execute(select))["test"] == "original"
            for i in range(55):
                db.execute("INSERT INTO history(body) VALUES (?)", (str(i),))
                db.execute(sql("DELETE FROM history WHERE"))
            assert list(db.execute(history)) == [(str(i), 0) for i in range(54, 4, -1)]
            db.execute("UPDATE history SET created = 123 WHERE body = '54'")
            assert db.execute(history).fetchone() == ("54", 123)
            db.execute('DELETE FROM history')
            assert not db.execute(history).fetchall() and len(list(db.execute(select))) == 3
with closing(sqlite3.connect(":memory:")) as legacy, legacy:
    legacy.execute("CREATE TABLE history (id INTEGER PRIMARY KEY, body TEXT NOT NULL)")
    legacy.execute("INSERT INTO history(body) VALUES ('A saved draft')")
    legacy.execute(sql("ALTER TABLE history"))
    assert legacy.execute(sql("SELECT body")).fetchone() == ("A saved draft", 0)

print("SQLite isolation, rollback, persistence, restore, history cap, clear and date migration passed")
