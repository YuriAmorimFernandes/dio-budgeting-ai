#  API Inteligente de Orçamento Financeiro (Spring AI)

## O que o projeto faz
Este projeto é a entrega final do **Desafio de Projeto com Spring AI** da trilha de Spring Boot da [Digital Innovation One (DIO)](https://www.dio.me/).

Trata-se de uma API REST robusta que funciona como um assistente financeiro de voz. O sistema automatiza o fluxo de entrada de despesas: ele recebe um comando de áudio não estruturado (ex: *"Passei na farmácia rapidinho e deixei 80 reais em três itens"*), utiliza Inteligência Artificial para interpretar o contexto, extrai os dados estruturados (valor, categoria e descrição), valida as regras de negócio, salva a transação no banco de dados e, por fim, devolve uma resposta em áudio de alta fidelidade confirmando o sucesso da operação.

##  Como executar a aplicação
1. Clone este repositório e abra na sua IDE de preferência.
2. Configure as seguintes **Variáveis de Ambiente** no seu sistema ou na IDE para não expor suas chaves reais:
    * `GEMINI_API_KEY`: Sua chave de autenticação do Google AI Studio.
    * `ELEVENLABS_API_KEY`: Sua chave da plataforma ElevenLabs.
3. Na raiz do projeto, suba o container do banco de dados executando o comando `docker-compose up -d` no seu terminal (o arquivo `compose.yml` já possui credenciais seguras para desenvolvimento local).
4. Execute a aplicação inicializando a classe `BudgetingApplication`.

##  Qual melhoria você implementou
Para ir além do escopo base do desafio, transformei o projeto em uma aplicação mais segura, modular e com melhor experiência final, implementando as seguintes evoluções:

1. **Migração para Google Gemini Multimodal:** Substituí a stack baseada em OpenAI pelo provedor nativo do Google (`spring.ai.google.genai`). Mantive as propriedades originais da OpenAI comentadas no `application.properties` para demonstrar na prática como o Spring AI abstrai a troca de LLMs mantendo o baixo acoplamento da arquitetura.
2. **Client Customizado para ElevenLabs (TTS):** Para elevar a qualidade do feedback ao usuário, criei uma integração com a API da ElevenLabs. O sistema substitui as vozes robóticas padrão por retornos em `.mp3` de altíssima qualidade e naturalidade.
3. **Programação Defensiva no UseCase:** A IA pode "alucinar" ou extrair dados incorretos. Para proteger o banco de dados, implementei uma camada de validação no `PersistTransactionUseCase`. A aplicação barra valores negativos/zerados e categorias vazias *antes* de acionar o repositório, garantindo a integridade dos dados.
4. **Isolamento e Segurança de Credenciais:** Refatorei o código para consumir chaves de API via variáveis de ambiente (`${...}`), eliminando o risco de vazar *tokens* sensíveis no controle de versão (GitHub).

##  Quais tecnologias foram usadas
* **Java 21+**
* **Spring Boot 3**
* **Spring AI** (Integração Core com LLMs e Function Calling)
* **Google Gemini / AI Studio** (LLM Multimodal)
* **API ElevenLabs** (Processamento de Text-to-Speech)
* **MySQL** (Persistência via Spring Data JPA)
* **Docker Compose** (Gerenciamento do ambiente de banco de dados isolado)

##  Como testar o fluxo principal
A API expõe o endpoint `POST /api/gemini/transact`, que deve receber um arquivo de áudio via `multipart/form-data`.

**Contexto do Teste Realizado:**
O arquivo de áudio enviado continha a fala: *"Passei na farmácia rapidinho e deixei 80 reais em três itens."*

Abaixo estão as evidências do sistema executando o fluxo completo:

**1. Requisição e Retorno (Postman):** Envio do áudio e devolução do áudio de confirmação (Status 200).
![Requisição e Resposta no Postman](postman.png)
![Retorno no Postman](postmanResposta.png)

**2. O Cérebro da IA (Tool Calling):** Logs da aplicação comprovando o momento em que a IA decide de forma autônoma acionar o método `persist-transaction` e injetar os dados no SQL.
![Logs de Tool Calling](postmanRespostaT.png)

**3. Persistência de Dados (MySQL):** Banco de dados confirmando que a IA extraiu corretamente o valor (8000 centavos = 80 reais), a categoria (PHARMA) e a descrição a partir de uma fala informal.
![Banco de Dados MySQL](bancoDeDados.png)

## 🧠 O que você aprendeu durante o desafio
* **Tool Calling (Function Calling) na Prática:** Entendi como transformar um LLM de um simples "gerador de texto" para um agente autônomo, capaz de tomar a decisão de acionar métodos Java e interagir com o banco de dados.
* **Comportamento do Java com Tipos Primitivos:** Durante o desenvolvimento da validação de dados, consolidei o entendimento sobre a diferença entre classes Wrapper e tipos primitivos (como `long`), entendendo por que o compilador bloqueia checagens de `null` em primitivos, já que eles assumem um valor padrão (zero).
* **Leitura de Logs e Rastreabilidade:** Aprendi a monitorar o fluxo interno do Spring AI ativando o nível de `DEBUG` e as queries do Hibernate (`show-sql`), o que foi fundamental para provar que a IA estava realmente chamando as funções locais de forma correta.
* **Design Pattern e Abstração:** Compreendi o real valor de usar um ecossistema como o Spring AI, que cria uma interface única, permitindo plugar ou remover modelos diferentes (OpenAI, Gemini, etc.) sem precisar reescrever a regra de negócio da aplicação.