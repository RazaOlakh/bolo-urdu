"""Exercise the Android dictionary SQL contract using a temporary SQLite file."""
from pathlib import Path
import re
import sqlite3
import tempfile

source = (Path(__file__).resolve().parents[1] / "src/Lexicon.java").read_text(encoding="utf-8")
schema = re.search(r'db.execSQL\("([^"]+)"', source)[1]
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
print("SQLite rollback, uniqueness, update, delete and persistence passed")
