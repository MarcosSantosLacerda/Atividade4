# 💾 Pokédex Full Stack - React + Spring Boot + MongoDB

Atividade 04. A Pokédex da Atividade 03 (React + Vite) deixou de ler o `pokedex-data.json` e agora
consome uma **API REST em Spring Boot** que persiste os dados no **MongoDB**.

**Dupla:** Marcos Henrique Santos Lacerda e _Nome 2_ (Pair Programming)

```
Script_Pokedex.sql → MongoDB → Spring Boot REST API → React + Vite
```

## 📁 Estrutura

```
pokedex/
├── backend/            Spring Boot (controller, service, repository, model)
├── frontend/           React + Vite (Atividade 03 integrada à API)
├── tools/sql_to_json.py   Converte o Script_Pokedex.sql nos JSONs de seed
├── Script_Pokedex.sql
└── README.md
```

## 🔐 Configuração do MongoDB

**Opção A: MongoDB Atlas (recomendado)**

1. Crie um cluster gratuito em [mongodb.com/atlas](https://www.mongodb.com/atlas).
2. Em **Database Access**, crie um usuário e senha.
3. Em **Network Access**, libere o seu IP.
4. Em **Connect → Drivers**, copie a string de conexão e defina a variável de ambiente
   (a senha nunca vai para o GitHub):

```bash
# Linux/macOS
export MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster.mongodb.net/pokedex?retryWrites=true&w=majority"

# Windows (PowerShell)
$env:MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster.mongodb.net/pokedex?retryWrites=true&w=majority"
```

**Opção B: MongoDB local.** Sem `MONGODB_URI`, o backend usa `mongodb://localhost:27017/pokedex`.

## 🗄️ Modelo de dados e carga inicial

O `Script_Pokedex.sql` foi adaptado ao modelo de documentos. Três coleções:

| Coleção | Origem no SQL | Documento |
|---------|---------------|-----------|
| `pokemons` | `Pokemon` + `Rel_Pokemon_Type` | `{ _id, name, stats{hp, attack, defense, specialAttack, specialDefense, speed}, types[{id, name}] }` |
| `types` | `Types` | `{ _id, name }` |
| `trainers` | `Trainers` + `Rel_Trainer_Pokemon` | `{ _id, name, badges, pokemonIds[] }` |

Os tipos ficam **embutidos** em cada Pokémon e o time de cada treinador vira uma lista de ids
(que pode repetir, como os 3 Venonat do Koga). O Mew (#151) não tem tipos no script, então fica
com a lista vazia e o React o exibe como `Typeless`.

`python3 tools/sql_to_json.py` lê o `Script_Pokedex.sql` e gera os JSONs em
`backend/src/main/resources/seed/`. Na **primeira execução**, o backend importa esses arquivos
(cada coleção só é populada se estiver vazia).

## ▶️ Executando

**1. Backend** (Java 17+, Maven), na pasta `backend`:

```bash
mvn spring-boot:run        # http://localhost:8080
mvn test                   # testes unitários
```

**2. Frontend** (Node 18+), na pasta `frontend`:

```bash
npm install
npm run dev                # http://localhost:5173
```

O frontend usa `VITE_API_URL` (padrão `http://localhost:8080/api`). O CORS do backend libera
`http://localhost:5173` (`pokedex.cors.allowed-origins`).

## 🌐 Endpoints

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/pokemons` | Lista todos (filtros opcionais `?name=pika&type=Electric`) |
| GET | `/api/pokemons/{id}` | Busca por ID |
| POST | `/api/pokemons` | Cadastra (o `id` é gerado se omitido) |
| PUT | `/api/pokemons/{id}` | Atualiza |
| DELETE | `/api/pokemons/{id}` | Remove (204) e tira o Pokémon do time dos treinadores |
| GET | `/api/types` | Lista os tipos |
| GET | `/api/trainers` | Lista os treinadores |
| GET | `/api/trainers/{id}` | Busca um treinador |

Erros (JSON com `mensagem`): `400` validação ou tipo inexistente, `404` não encontrado, `409` id já existente.

Exemplo de `POST /api/pokemons` (no cadastro basta o `id` do tipo; o servidor preenche o nome):

```json
{
  "name": "Pidgey",
  "stats": { "hp": 40, "attack": 45, "defense": 40, "specialAttack": 35, "specialDefense": 35, "speed": 56 },
  "types": [{ "id": 1 }, { "id": 10 }]
}
```

## ⚛️ Integração React

- `frontend/src/services/api.js`: todas as chamadas à API.
- `frontend/src/App.jsx`: carrega Pokémon, tipos e treinadores da API, com telas de carregamento e erro.
- `frontend/src/components/PokemonForm.jsx`: formulário (modal) de cadastro e edição.
- `PokemonDetails.jsx`: botões **Editar** e **Excluir** (com confirmação).
- Pesquisa, filtro por tipo, favoritos, comparação, ordenação e treinadores continuam como na Atividade 03.

## ⭐ Desafios opcionais implementados

- Consulta de Pokémon por tipo e busca por nome na API (`?type=` e `?name=`)
- Treinadores persistidos no MongoDB, com a relação treinador × Pokémon
