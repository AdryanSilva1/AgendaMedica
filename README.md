# 🩺 Agenda Médica

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![CSV](https://img.shields.io/badge/Persist%C3%AAncia-CSV-217346?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Conclu%C3%ADdo-success?style=for-the-badge)

## 📖 Sobre o projeto

O Agenda Médica é um sistema de gerenciamento de consultas médicas desenvolvido como parte do Projeto de Bloco de Desenvolvimento Back-End do Instituto Infnet.

O sistema tem como objetivo facilitar o agendamento de consultas e a organização da agenda de um consultório médico, utilizando uma interface de linha de comando integrada a uma API REST.

---

## 🚀 Funcionalidades

### 👤 Paciente

- Cadastro e login.
- Consulta de médicos e especialidades.
- Consulta de valores.
- Busca de horários disponíveis.
- Agendamento de consultas.
- Cancelamento e reagendamento.
- Consulta dos próprios agendamentos.

### 👨‍⚕️ Médico

- Cadastro de disponibilidade.
- Consulta da agenda.
- Bloqueio e desbloqueio de horários.
- Registro de presença e ausência dos pacientes.
- Consulta de horas trabalhadas.

### ⚙️ Administrador

- Cadastro de administradores e médicos.
- Cadastro de especialidades.
- Gerenciamento dos valores das consultas.
- Consulta de agendamentos.
- Acompanhamento de indicadores.

---

## 🛠️ Tecnologias utilizadas

| Tecnologia | Finalidade |
|------------|------------|
| Java 21 | Linguagem de programação |
| Spring Boot 3.5.0 | Desenvolvimento da API REST |
| Maven | Gerenciamento de dependências |
| CSV | Persistência dos dados |
| IntelliJ IDEA | Ambiente de desenvolvimento |
| JUnit 5 | Testes automatizados |
| Mockito | Simulação de repositórios nos testes |

---

## 📂 Estrutura do projeto

```text
AgendaMedica/
├── dados/
├── docs/
│   ├── TP1.pdf
│   ├── TP2.pdf
│   ├── TP3.pdf
│   ├── TP4.pdf
│   ├── TP5.pdf
│   └── testes-automatizados.png
├── src/
│   ├── main/
│   │   └── java/br/edu/infnet/
│   │       ├── controlador/
│   │       ├── interfaceusuario/
│   │       ├── modelo/
│   │       ├── repositorio/
│   │       ├── servico/
│   │       └── Main.java
│   └── test/
│       └── java/br/edu/infnet/
│           ├── modelo/
│           └── servico/
├── pom.xml
└── README.md
```

| Pacote | Responsabilidade |
|--------|------------------|
| controlador | Endpoints da API REST |
| interfaceusuario | Menus e interação com o usuário |
| modelo | Entidades do sistema |
| repositorio | Leitura e gravação dos dados |
| servico | Regras de negócio |

### Documentação acadêmica

A pasta `docs/` contém os cinco TPs revisados e a captura de tela da execução dos testes automatizados.

- [TP1 — Levantamento de requisitos](docs/Adryan_SilvaSantos_PB_TP1.pdf)
- [TP2 — Casos de uso](docs/Adryan_SilvaSantos_PB_TP2.pdf)
- [TP3 — Modelagem de classes e persistência](docs/Adryan_SilvaSantos_PB_TP3.pdf)
- [TP4 — Alterações de requisitos](docs/Adryan_SilvaSantos_PB_TP4.pdf)
- [TP5 — Implementação final e testes](docs/adryan_santos_PB_TP5.pdf)
- [Evidência dos testes automatizados](docs/testes-automatizados.png)
---

## 🔄 Funcionamento do sistema

```mermaid
flowchart TD
    A[Usuário] --> B[Interface de Terminal]
    B --> C[API REST]
    C --> D[Controladores]
    D --> E[Serviços]
    E --> F[Repositórios]
    F --> G[Arquivos CSV]
```

---

## 💻 Como executar

### Pré-requisitos

- Java 21.
- Maven.
- IntelliJ IDEA.

### Passo a passo

1. Clone ou baixe o repositório.
2. Abra o projeto no IntelliJ IDEA.
3. Aguarde o carregamento das dependências do Maven.
4. Execute a classe `Main.java`.
5. Execute a classe `Terminal.java`.

A API estará disponível em:

```text
http://localhost:8080/api
```

No primeiro acesso, será possível cadastrar o administrador inicial do sistema.

---

## 💾 Persistência dos dados

Os dados são armazenados em arquivos CSV na pasta `dados/`.

Dessa forma, os registros são mantidos mesmo após o encerramento do sistema, sem a necessidade de instalar um banco de dados externo.

---

## 🧪 Testes automatizados

Os testes foram desenvolvidos com JUnit 5 e Mockito para verificar o comportamento das entidades e as principais regras de negócio. Nos testes dos serviços, os repositórios são simulados para evitar alterações nos arquivos CSV reais.

| Classe | Testes |
|--------|-------:|
| EspecialidadeTest | 3 |
| DisponibilidadeTest | 2 |
| HorarioConsultaTest | 5 |
| ConsultaTest | 5 |
| EspecialidadeServicoTest | 6 |
| AgendaServicoTest | 7 |
| **Total** | **28** |

**Resultado da execução local:** 28 testes aprovados, sem falhas, erros ou testes ignorados (`BUILD SUCCESS`).

A captura de tela da execução está disponível em [docs/testes-automatizados.png](docs/testes-automatizados.png).

### Como executar os testes

No IntelliJ IDEA, clique com o botão direito na pasta `src/test/java` e selecione a opção de executar todos os testes.

Também é possível executar pelo terminal, na raiz do projeto, caso o Maven esteja instalado e configurado:

```bash
mvn test
```

---

## ⚠️ Aviso sobre o escopo

> Durante a implementação final, foram realizados alguns ajustes nos requisitos definidos nas etapas anteriores do projeto.

- As notificações automáticas foram retiradas devido à complexidade de integração com serviços externos.
- A consulta de preços de exames foi retirada, pois o consultório não realiza exames, apenas orienta os pacientes sobre os locais onde podem realizá-los.
- Os valores das consultas são definidos por especialidade médica, mantendo as consultas de retorno gratuitas.
- O valor e a situação do preço são armazenados diretamente em `especialidades.csv`, nos campos `valorConsulta` e `precoAtivo`, sem uma entidade ou arquivo separado de preços.
- A primeira consulta utiliza o preço ativo da especialidade selecionada. O reagendamento mantém o valor original da consulta.

---

## 📚 Etapas do projeto

- [x] TP1 — Levantamento de requisitos.
- [x] TP2 — Modelagem dos casos de uso.
- [x] TP3 — Modelagem de classes e relacionamentos.
- [x] TP4 — Alterações de requisitos.
- [x] TP5 — Implementação final do sistema.
- [x] Revisão do código e inclusão dos testes automatizados.

---

## 🎓 Informações acadêmicas

| Informação | Descrição |
|------------|-----------|
| Instituição | Instituto Infnet |
| Graduação | Análise e Desenvolvimento de Sistemas |
| Disciplina | Projeto de Bloco: Desenvolvimento Back-End |
| Metodologia | RUP — Rational Unified Process |
| Etapa | Entrega final do Projeto de Bloco |
| Ano | 2026 |

---

## 👨‍💻 Autor

**Adryan da Silva Santos**

[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/AdryanSilva1)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/adryan-silva-santos/)

---

<p align="center">
  Desenvolvido para fins acadêmicos — Instituto Infnet, 2026.
</p>
