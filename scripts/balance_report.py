#!/usr/bin/env python3
"""Generate a numerical Jutsu balance report in Markdown from jutsu JSON files."""

import json
from pathlib import Path

# Default chakra configuration values from NarutoConfig.java
STARTING_CHAKRA = 100.0
MAX_CHAKRA_CONFIG = 1000.0
TICKS_PER_SECOND = 20.0

REPO_ROOT = Path(__file__).resolve().parent.parent
JUTSU_DIR = REPO_ROOT / "src" / "main" / "resources" / "data" / "narutomod" / "jutsus"


def load_jutsus(jutsu_dir: Path) -> list[dict]:
    """Load all jutsu JSON files in deterministic alphabetical order."""
    entries = []
    for path in sorted(jutsu_dir.glob("*.json"), key=lambda p: p.stem):
        with path.open("r", encoding="utf-8") as f:
            data = json.load(f)

        chakra_cost = float(data.get("chakra_cost", 0.0))
        stamina_cost = float(data.get("stamina_cost", 0.0))
        cooldown_ticks = int(data.get("cooldown_ticks", 0))
        cooldown_sec = cooldown_ticks / TICKS_PER_SECOND
        base_damage = float(data.get("base_damage", 0.0))

        if cooldown_ticks > 0 and base_damage > 0:
            dps_val = base_damage / cooldown_sec
            dps_str = f"{dps_val:.2f}"
        elif cooldown_ticks == 0 and base_damage > 0:
            dps_val = None
            dps_str = "burst"
        else:
            dps_val = None
            dps_str = "-"

        if chakra_cost > 0:
            dpc_val = base_damage / chakra_cost
            dpc_str = f"{dpc_val:.2f}"
            casts_int = int(STARTING_CHAKRA // chakra_cost)
            if chakra_cost > STARTING_CHAKRA:
                casts_str = "0 (requires >100 max chakra)"
            else:
                casts_str = str(casts_int)
        else:
            dpc_val = None
            dpc_str = "-"
            casts_int = None
            casts_str = "-"

        entries.append(
            {
                "name": path.stem,
                "chakra_cost": chakra_cost,
                "stamina_cost": stamina_cost,
                "cooldown_ticks": cooldown_ticks,
                "cooldown_sec": cooldown_sec,
                "base_damage": base_damage,
                "dps_val": dps_val,
                "dps_str": dps_str,
                "dpc_val": dpc_val,
                "dpc_str": dpc_str,
                "casts_int": casts_int,
                "casts_str": casts_str,
            }
        )
    return entries


def format_table(rows: list[dict]) -> list[str]:
    """Render a list of jutsu entries as a Markdown table."""
    lines = [
        "| Jutsu | Chakra Cost | Stamina Cost | Cooldown (ticks / s) | Base Damage | DPS | Damage / Chakra | Casts @ 100 Chakra |",
        "| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |",
    ]
    for r in rows:
        cd_str = f"{r['cooldown_ticks']}t ({r['cooldown_sec']:.2f}s)"
        lines.append(
            f"| `{r['name']}` | {r['chakra_cost']:.1f} | {r['stamina_cost']:.1f} | "
            f"{cd_str} | {r['base_damage']:.1f} | {r['dps_str']} | "
            f"{r['dpc_str']} | {r['casts_str']} |"
        )
    return lines


def generate_report(entries: list[dict]) -> str:
    """Build the complete Markdown balance report."""
    damaging = [e for e in entries if e["base_damage"] > 0]
    utility = [e for e in entries if e["base_damage"] == 0]

    damaging.sort(
        key=lambda e: (
            -(e["dps_val"] if e["dps_val"] is not None else -1.0),
            -e["base_damage"],
            e["name"],
        )
    )
    utility.sort(key=lambda e: e["name"])

    numeric_dps = [e for e in damaging if e["dps_val"] is not None]
    highest_dps = max(numeric_dps, key=lambda e: (e["dps_val"], e["base_damage"]))
    highest_dmg = max(damaging, key=lambda e: (e["base_damage"], e["chakra_cost"]))
    highest_chakra = max(entries, key=lambda e: (e["chakra_cost"], e["base_damage"]))
    over_starting = [e for e in entries if e["chakra_cost"] > STARTING_CHAKRA]

    out: list[str] = []
    out.append("# Jutsu Balance Report")
    out.append("")
    out.append(
        "> **Disclaimer:** This is a **purely numerical throughput and cost-efficiency report** "
        "computed directly from static jutsu JSON definitions. It does **not** measure multi-hit or "
        "damage-over-time (tick) damage, range, area of effect (AoE), crowd control, clan/rank "
        "unlock requirements, or perceived player balance."
    )
    out.append("")
    out.append("## Configuration Reference")
    out.append("")
    out.append(f"- **Starting Chakra (`STARTING_CHAKRA`):** `{STARTING_CHAKRA:.1f}` (`NarutoConfig.java` default)")
    out.append(f"- **Max Chakra Config (`MAX_CHAKRA_CONFIG`):** `{MAX_CHAKRA_CONFIG:.1f}` (`NarutoConfig.java` default)")
    out.append(f"- **Tick Rate:** `{int(TICKS_PER_SECOND)}` ticks/second")
    out.append("")
    out.append("## Summary Statistics")
    out.append("")
    out.append(f"- **Total Jutsus:** {len(entries)}")
    out.append(f"- **Damaging Jutsus (`base_damage > 0`):** {len(damaging)}")
    out.append(f"- **Utility, Mobility & Mode Jutsus (`base_damage == 0`):** {len(utility)}")
    out.append(
        f"- **Highest DPS:** `{highest_dps['name']}` ({highest_dps['dps_str']} DPS, "
        f"{highest_dps['base_damage']:.1f} dmg / {highest_dps['cooldown_sec']:.2f}s)"
    )
    out.append(
        f"- **Highest Base Damage:** `{highest_dmg['name']}` ({highest_dmg['base_damage']:.1f} dmg, "
        f"{highest_dmg['chakra_cost']:.1f} chakra)"
    )
    out.append(
        f"- **Highest Chakra Cost:** `{highest_chakra['name']}` ({highest_chakra['chakra_cost']:.1f} chakra)"
    )
    if over_starting:
        over_list = ", ".join(
            f"`{e['name']}` ({e['chakra_cost']:.1f} chakra)" for e in over_starting
        )
        out.append(
            f"- **Jutsus Exceeding Starting Chakra (`>{STARTING_CHAKRA:.0f}`):** {over_list}"
        )
    else:
        out.append(f"- **Jutsus Exceeding Starting Chakra (`>{STARTING_CHAKRA:.0f}`):** None")
    out.append("")
    out.append(f"## Damaging Jutsus ({len(damaging)})")
    out.append("")
    out.append("Sorted by DPS (descending).")
    out.append("")
    out.extend(format_table(damaging))
    out.append("")
    out.append(f"## Utility, Mobility & Mode Jutsus ({len(utility)})")
    out.append("")
    out.append("Sorted alphabetically by name.")
    out.append("")
    out.extend(format_table(utility))
    out.append("")

    return "\n".join(out)


def main() -> None:
    entries = load_jutsus(JUTSU_DIR)
    print(generate_report(entries), end="")


if __name__ == "__main__":
    main()
