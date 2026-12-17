"""Execute actual Kotlin SQL templates against SQLite, including missing journal."""
import re
import sqlite3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "app/src/main/java/jp/co/tenposinfo/register"
sync = (SRC / "BusinessSyncFoundation.kt").read_text()
snap = (SRC / "PrintDocumentSnapshotV136.kt").read_text()
reg = (SRC / "RegisterDatabase.kt").read_text()

helper = sync.split("internal fun ensureSalesJournalTable(db: SQLiteDatabase)", 1)[1].split('""".trimIndent()', 1)[0]
ddl = helper.split('"""', 1)[1].strip()
assert ddl.startswith("CREATE TABLE IF NOT EXISTS sales_journal")
core = sync.split("fun ensureCore(db: SQLiteDatabase)", 1)[1].split("internal fun ensureSalesJournalTable", 1)[0]
assert "ensureSalesJournalTable(db)" in core
sale = snap.split("fun ensureSale(db: SQLiteDatabase)", 1)[1].split("fun ensureDocument", 1)[0]
assert sale.index("JournalOutboxSchema.ensureSalesJournalTable(db)") < sale.index("UPDATE print_jobs")
assert "PrintDocumentSnapshotSchemaV136.ensureSale(db)" in reg.split("override fun onOpen", 1)[1].split("fun loadProducts", 1)[0]

templates = re.findall(r'"""(.*?)"""\.trimIndent\(\)', sale, re.S)
update = next(x.strip() for x in templates if x.strip().startswith("UPDATE print_jobs"))
trigger = next(x.strip() for x in templates if x.strip().startswith("CREATE TRIGGER"))
def interpolate(sql):
    replacements = {
        "PrintDocumentSnapshotV136.SCHEMA_VERSION": "1",
        "PrintDocumentSnapshotV136.SALE_JOB_REFERENCE_SCHEMA": "jp.co.tenposinfo.tsuguregi.print-job.sale-reference",
        "JournalEventType.SALE.name": "SALE",
    }
    for key, val in replacements.items():
        sql = sql.replace("$" + "{" + key + "}", val)
    sql = sql.replace("$SALE_INSERT_TRIGGER", "trg_v136_sale_print_payload_reference")
    assert "$" not in sql, sql
    return sql

update, trigger = interpolate(update), interpolate(trigger)
import json

for legacy in (False, True):
    with sqlite3.connect(":memory:") as db:
        db.execute("CREATE TABLE print_jobs(id INTEGER PRIMARY KEY, sale_id INTEGER NOT NULL, paper_width_mm INTEGER NOT NULL, printer_id TEXT NOT NULL, printable_dot_width INTEGER NOT NULL, payload_version INTEGER NOT NULL DEFAULT 1, payload_json TEXT)")
        if legacy:
            db.execute("INSERT INTO print_jobs VALUES(1, 41, 80, 'printer-1', 576, 1, NULL)")
            db.execute("INSERT INTO print_jobs VALUES(2, 42, 58, 'printer-1', 384, 1, 'existing')")
        # Original order crashes even if print_jobs is empty.
        try:
            db.execute(update)
        except sqlite3.OperationalError as e:
            assert "no such table: sales_journal" in str(e)
        else:
            raise AssertionError("Original crash did not reproduce")
        # Actual new dependency DDL, then the original unchanged SQL.
        db.execute(ddl)
        db.execute(update)
        db.execute(trigger)
        if legacy:
            rows = db.execute("SELECT payload_json FROM print_jobs ORDER BY id").fetchall()
            assert json.loads(rows[0][0])["saleId"] == 41
            assert rows[1][0] == "existing"
        # A preexisting frozen journal is preferred over the legacy reference.
        payload = '{"syn003FrozenPrint":{"text":"original"}}'
        db.execute("INSERT INTO sales_journal VALUES(?, ?, ?, ?, ?, ?)",
                   ("event-43", "2026-12-07", "SALE", "43", payload, 1))
        db.execute("INSERT INTO print_jobs VALUES(3, 43, 80, 'printer-1', 576, 1, NULL)")
        assert db.execute("SELECT payload_json FROM print_jobs WHERE id=3").fetchone()[0] == payload
        # Re-open: idempotent DDL/backfill, no overwrite of any existing journal.
        db.execute(ddl)
        db.execute(update)
        assert db.execute("SELECT payload_json FROM sales_journal WHERE event_id='event-43'").fetchone()[0] == payload
        assert db.execute("SELECT payload_json FROM print_jobs WHERE id=3").fetchone()[0] == payload
        assert db.execute("PRAGMA integrity_check").fetchone()[0] == "ok"
        print("PASS:", "legacy existing rows" if legacy else "fresh empty print_jobs")
print("V196 startup journal dependency: PASS")
