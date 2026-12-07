#!/usr/bin/env python3
"""
Converte o Script_Pokedex.sql nos 3 JSONs usados para popular o MongoDB.

Uso (na raiz do repositorio):
    python3 tools/sql_to_json.py

Gera em backend/src/main/resources/seed/: types.json, pokemons.json e trainers.json.
Modelo de documentos (tipos embutidos em cada Pokemon; time do treinador como lista de ids):
    pokemon : { id, name, stats{hp,attack,defense,specialAttack,specialDefense,speed}, types[{id,name}] }
    type    : { id, name }
    trainer : { id, name, badges, pokemonIds[] }
"""
import json
import re
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
SQL = RAIZ / "Script_Pokedex.sql"
SAIDA = RAIZ / "backend" / "src" / "main" / "resources" / "seed"


def valores(linha):
    """Quebra '1, 'Farfetch''d', 52' em [1, "Farfetch'd", 52], respeitando aspas."""
    itens, atual, aspas, i = [], "", False, 0
    while i < len(linha):
        c = linha[i]
        if aspas:
            if c == "'" and i + 1 < len(linha) and linha[i + 1] == "'":
                atual += "'"
                i += 1
            elif c == "'":
                aspas = False
            else:
                atual += c
        elif c == "'":
            aspas = True
        elif c == ",":
            itens.append(atual.strip())
            atual = ""
        else:
            atual += c
        i += 1
    itens.append(atual.strip())
    return [int(v) if re.fullmatch(r"-?\d+", v) else v for v in itens]


def ler_tabelas(texto):
    """Devolve {tabela: [linhas]} lendo os blocos INSERT INTO ... VALUES (...), (...);"""
    tabelas = {}
    for m in re.finditer(r"INSERT INTO\s+(\w+)\s*\([^)]*\)\s*VALUES(.*?);", texto, re.S | re.I):
        nome, corpo = m.group(1), m.group(2)
        linhas = []
        for ln in corpo.splitlines():
            ln = ln.strip()
            if ln.startswith("("):
                linhas.append(valores(ln.rstrip(",;").strip()[1:-1]))
        tabelas[nome] = linhas
    return tabelas


def main():
    t = ler_tabelas(SQL.read_text(encoding="utf-8"))

    tipos = [{"id": i, "name": n} for i, n in t["Types"]]
    tipo_por_id = {x["id"]: x for x in tipos}

    tipos_do_pokemon = {}
    for id_pokemon, id_tipo in t["Rel_Pokemon_Type"]:
        tipos_do_pokemon.setdefault(id_pokemon, []).append(dict(tipo_por_id[id_tipo]))

    pokemons = [
        {
            "id": i,
            "name": nome,
            "stats": {"hp": hp, "attack": atk, "defense": df,
                      "specialAttack": spa, "specialDefense": spd, "speed": spe},
            "types": tipos_do_pokemon.get(i, []),
        }
        for i, nome, hp, atk, df, spa, spd, spe in t["Pokemon"]
    ]

    time = {}
    for id_treinador, id_pokemon in t["Rel_Trainer_Pokemon"]:
        time.setdefault(id_treinador, []).append(id_pokemon)
    treinadores = [
        {"id": i, "name": nome, "badges": insignias, "pokemonIds": time.get(i, [])}
        for i, nome, insignias in t["Trainers"]
    ]

    SAIDA.mkdir(parents=True, exist_ok=True)
    for arquivo, dados in (("types.json", tipos), ("pokemons.json", pokemons), ("trainers.json", treinadores)):
        (SAIDA / arquivo).write_text(json.dumps(dados, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(f"{arquivo}: {len(dados)} documentos")


if __name__ == "__main__":
    main()
