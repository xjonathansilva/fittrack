# FitTrack

**Diário de treinos para Android, offline, feito em Kotlin com SQLite.**

O FitTrack registra os treinos de musculação e cardio, guarda tudo no próprio aparelho e mostra se a meta de dias da semana está sendo cumprida. Não precisa de internet nem de conta.

[Ver a página de apresentação](https://xjonathansilva.github.io/fittrack/)

<p>
  <img src="docs/img/menu.webp" width="24%" alt="Menu com a meta da semana e os últimos treinos">
  <img src="docs/img/novo-treino.webp" width="24%" alt="Formulário de novo treino">
  <img src="docs/img/meus-treinos.webp" width="24%" alt="Lista de treinos com botões de editar e excluir">
  <img src="docs/img/progresso.webp" width="24%" alt="Progresso da semana com barras por grupo muscular">
</p>

## Funcionalidades

- **Registro de treinos:** exercício, grupo muscular, data, carga, intensidade, aquecimento e se o treino foi terminado.
- **Formulário que se adapta:** em Cardio, a carga (kg) dá lugar à distância (km); em "Outra", aparece um campo para digitar a atividade.
- **Edição e exclusão:** em cada item da lista, com confirmação antes de apagar.
- **Meta semanal:** de 1 a 7 dias. Um dia conta quando tem pelo menos um treino registrado.
- **Progresso da semana:** dias treinados, exercícios de cada dia, grupos musculares, intensidade e treinos terminados.
- **Validação no próprio campo:** mensagens de erro junto do que precisa ser corrigido, sem aceitar datas futuras.
- **Tema claro e escuro**, conforme a configuração do aparelho.

## Tecnologias

| Parte | O que foi usado |
|---|---|
| Linguagem | Kotlin |
| Interface | Android Views (XML), ConstraintLayout, Material 3 |
| Dados | SQLite, com `SQLiteOpenHelper` e um DAO próprio |
| Preferências | `SharedPreferences` (meta semanal) |
| Build | Gradle 9.6, Android Gradle Plugin 9.0.1 |
| Android | Mínimo 8.0 (API 26), compilado com a API 36 |

## Como rodar

**Pelo Android Studio** (Panda 2025.3 ou mais novo)

1. Clone o repositório:
   ```bash
   git clone https://github.com/xjonathansilva/fittrack.git
   ```
2. Em **Open**, escolha a pasta `fittrack` e espere o Gradle sincronizar. A primeira vez precisa de internet.
3. Se o Android Studio sugerir atualizar o Android Gradle Plugin, recuse: a versão foi fixada para manter a compatibilidade.
4. Rode em um emulador ou aparelho com Android 8.0 ou mais novo.

**Pela linha de comando** (JDK 17 ou mais novo e Android SDK 36)

Defina `ANDROID_HOME` com o caminho do SDK, ou crie um `local.properties` a partir de [`local.properties.example`](local.properties.example). Depois:

```bash
./gradlew assembleDebug    # gera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug     # instala no emulador ou aparelho conectado
```

No Windows, use `gradlew.bat`.

**Login de demonstração:** usuário `jonathan` ou `visitante`, senha `1234`. São credenciais fictícias, fixas no código só para a demonstração.

## Como funciona

```mermaid
flowchart LR
    Login --> Menu
    Menu --> Novo[Novo treino]
    Menu --> Lista[Meus treinos]
    Menu --> Progresso[Meu progresso]
    Menu --> Ajuda[Como usar o app]
    Menu --> Editar[Editar treino]
    Lista --> Editar
    Novo --> DAO[TreinoDao]
    Editar --> DAO
    Lista --> DAO
    Progresso --> DAO
    DAO --> DB[(SQLite)]
```

Algumas decisões do projeto:

- **Atualizar sem perder dados:** o banco está na versão 3. O `onUpgrade` acrescenta as colunas novas com `ALTER TABLE` e mantém os treinos já salvos.
- **Um formulário para duas telas:** cadastro e edição usam o mesmo layout e a mesma validação, em `FormularioTreino`.
- **Porcentagens que somam 100%:** os gráficos arredondam pelo método do maior resto.
- **Cor com significado:** cada grupo muscular tem o mesmo selo em todas as telas; verde indica treino terminado e vermelho, exclusão.

## Estrutura

```
fittrack/
├── app/src/main/
│   ├── java/com/example/fittrack/
│   │   ├── *Activity.kt          # as 7 telas
│   │   ├── Treino.kt             # modelo de dados
│   │   ├── BancoHelper.kt        # cria e atualiza o banco
│   │   ├── TreinoDao.kt          # inserir, listar, atualizar e excluir
│   │   ├── FormularioTreino.kt   # campos e validação do treino
│   │   ├── Semana.kt, Meta.kt    # regras da semana e da meta
│   │   ├── Grupos.kt             # grupos musculares, cores e ícones
│   │   ├── *Adapter.kt           # lista de treinos e seletor de grupo
│   │   ├── Visual.kt             # barras, cartão da meta e diálogos
│   │   └── Credenciais.kt        # usuários de demonstração
│   └── res/                      # layouts, ícones, cores e temas
├── docs/                         # página de apresentação e imagens
└── gradle/                       # Gradle Wrapper
```

## Limitações e próximos passos

- O login é só demonstrativo: não há cadastro de usuários nem autenticação real, e todos os usuários veem os mesmos treinos.
- Os dados ficam apenas no aparelho, sem sincronização entre dispositivos.
- A carga é registrada por exercício, sem séries e repetições.

Ideias para evoluir: séries e repetições, gráficos por mês, lembretes nos dias de treino e backup.

## Autoria

Projeto acadêmico feito em dupla para a disciplina de Programação para Dispositivos Móveis da FATEC Mococa, no 2º semestre de 2026.

**Jonathan G. Silva** ([@xjonathansilva](https://github.com/xjonathansilva)) fez as telas de Login e Menu, o banco SQLite e os testes. As telas de cadastro, histórico e progresso ficaram com o outro integrante da dupla.
