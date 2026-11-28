# Documento de Visão — Assistente Conversacional por Voz

**Projeto:** TCC — Assistente Conversacional por Voz para Interação com Sistemas de Informação
**Versão:** 1.2
**Status:** Em elaboração
**Data:** 2026-11-18

---

## 1. Propósito

Este documento apresenta a visão geral do sistema proposto no Trabalho de Conclusão de Curso (TCC): o problema, os objetivos, o escopo, os stakeholders, a visão da solução e os requisitos de alto nível que orientam as etapas de análise, projeto, implementação e verificação.

O documento não substitui a especificação detalhada, que é mantida nos artefatos abaixo:

| Documento | Versão | Conteúdo |
|---|---|---|
| Requisitos do Sistema | 2.2 | RF01 a RF14 e RNF01 a RNF12, com critérios de aceitação, prioridades e rastreabilidade. |
| Especificação do Estudo de Caso | 0.4 | Domínio da biblioteca: entidades, regras, operações, erros, casos de uso, casos de teste (CT) e cenários conversacionais (CC). |
| Modelo de Arquitetura | 1.3 | Componentes, contrato lógico de ferramentas, fluxos, estado da tarefa e decisões de arquitetura. |

---

## 2. Contexto

Interfaces conversacionais por voz permitem interagir com sistemas computacionais em linguagem natural, reduzindo a dependência de menus, formulários e comandos rígidos.

A evolução recente dos modelos de linguagem (LLMs) ampliou esse cenário: além de gerar texto, um LLM pode interpretar solicitações e usar ferramentas externas para consultar ou modificar sistemas de informação, atuando como componente de orquestração entre a intenção do usuário e as operações do domínio.

O levantamento bibliográfico identificou duas frentes relevantes:

1. diretrizes e padrões para projeto de Interfaces de Usuário de Voz (VUIs) e agentes conversacionais, que destacam gerenciamento de contexto, redução da carga cognitiva, preenchimento de parâmetros, tratamento de ambiguidades, feedback, recuperação de erros, controle do usuário e transparência;
2. técnicas para uso de ferramentas por LLMs (Toolformer, API-Bank, Gorilla, ReAct), que mostram que esse uso envolve capacidades distintas: selecionar a ferramenta, gerar argumentos, executar e tratar erros.

O projeto usa as duas frentes como base para estruturar os requisitos e a arquitetura.

### 2.1 Posicionamento

Assistentes de voz comerciais (como Alexa e Google Assistente) oferecem integração com serviços por meio de plataformas e modelos de interação próprios. Este trabalho não pretende concorrer com eles: seu foco é **a engenharia de uma camada conversacional desacoplada**, em que um LLM interpreta a fala e propõe operações, mas a execução é controlada por software (validação, autorização, confirmação e tratamento de resultados), de forma que a mesma camada possa ser ligada a diferentes sistemas de informação por meio de ferramentas.

---

## 3. Problema

Integrar voz, LLMs e sistemas de informação vai além de gerar respostas em linguagem natural. O sistema precisa interpretar solicitações incompletas ou ambíguas, preservar o contexto entre turnos, identificar os parâmetros necessários, selecionar operações, produzir argumentos válidos, executar ferramentas e comunicar corretamente os resultados.

Além disso, uma solução tecnicamente funcional pode ter problemas de usabilidade: excesso de turnos, perda de contexto, dificuldade de recuperação após erros ou sobrecarga cognitiva, típica da natureza linear e efêmera do áudio. Há ainda um risco específico do uso de LLMs: o modelo pode afirmar ter realizado uma operação que não ocorreu ou executar uma operação indevida.

> **Problema central:** como projetar e implementar, de forma sistemática, um assistente conversacional por voz baseado em LLM e uso de ferramentas, capaz de interagir com um sistema de informação por meio de linguagem natural, mantendo mecanismos de contexto, tratamento de ambiguidades, recuperação de erros e controle da interação?

---

## 4. Objetivos

### 4.1 Objetivo geral

Projetar e implementar um assistente conversacional por voz, em português do Brasil, baseado em modelo de linguagem, capaz de interpretar solicitações em linguagem natural e usar ferramentas estruturadas para interagir com um sistema de informação, com arquitetura modular e desacoplada do domínio, verificada por cenários derivados dos requisitos e dos casos de uso.

### 4.2 Objetivos específicos

1. Consolidar diretrizes de VUI e técnicas de uso de ferramentas por LLMs em requisitos verificáveis.
2. Especificar um estudo de caso (domínio, regras de negócio e operações) e seus casos de uso.
3. Definir uma arquitetura modular que separe o núcleo conversacional do domínio e mantenha a execução das ferramentas sob controle do software.
4. Implementar um protótipo com entrada e saída por voz, gerenciamento de contexto, preenchimento de parâmetros, tratamento de ambiguidades, confirmação de operações e recuperação de erros.
5. Verificar o protótipo por meio de casos de teste e cenários conversacionais derivados dos requisitos e dos casos de uso.

---

## 5. Metodologia

O trabalho segue o **Processo Unificado**, de forma iterativa e incremental. Os artefatos (visão, requisitos, estudo de caso, arquitetura e casos de uso) são refinados ao longo das iterações, com rastreabilidade preservada entre eles. A implementação é feita em incrementos que entregam fatias funcionais do assistente, cada uma verificada pelos cenários correspondentes; o plano de iterações é um artefato próprio (seção 14).

A verificação é feita por cenários controlados e reproduzíveis, executados com entrada em texto sempre que possível, e com a camada de voz nos cenários que dependem dela. A avaliação experimental com métricas da literatura fica como trabalho futuro (seção 12).

---

## 6. Visão da solução

A solução é uma camada conversacional intermediária entre o usuário e um sistema de informação. O diagrama abaixo é uma representação conceitual simplificada; os componentes e fluxos estão detalhados no Modelo de Arquitetura v1.3.

```text
          Usuário
             ▲ │ voz
             │ ▼
┌──────────────────────────────┐
│  Interface Conversacional    │  reconhecimento (STT) e síntese (TTS) de fala
└──────────────┬───────────────┘
               ▼
┌──────────────────────────────┐
│  Núcleo Conversacional       │  interpretação (LLM), contexto, estado da tarefa,
│                              │  ambiguidades, política de diálogo, resposta
└──────────────┬───────────────┘
               │ propõe a chamada
               ▼
┌──────────────────────────────┐
│  Orquestrador de Ferramentas │  valida, autoriza, exige confirmação, executa
└──────────────┬───────────────┘
               ▼
┌──────────────────────────────┐
│  Ferramentas / Adaptador     │  contrato uniforme, resultados padronizados
└──────────────┬───────────────┘
               ▼
┌──────────────────────────────┐
│  Sistema de Informação       │  dados e regras de negócio
└──────────────────────────────┘
```

Duas decisões arquiteturais são centrais:

- **Desacoplamento:** o núcleo conversacional não depende das entidades nem das regras do domínio; interage com ele apenas por ferramentas registradas.
- **Controle da execução:** o LLM interpreta a fala, propõe chamadas e redige respostas, mas a validação, a autorização, a confirmação de operações de escrita e a execução são feitas por software. As regras de negócio permanecem no domínio.

---

## 7. Stakeholders e usuários

| Stakeholder | Papel e interesse |
|---|---|
| Usuário (leitor da biblioteca) | Usa o assistente por voz para consultar livros e empréstimos, pegar livros emprestados e devolvê-los. Espera respostas curtas, corretas e em português do Brasil, sem precisar de conhecimento técnico. |
| Desenvolvedor (autor do TCC) | Projeta, implementa e verifica a solução, e é responsável pelos artefatos de engenharia. |
| Orientador | Acompanha o escopo, a metodologia e a qualidade técnica do trabalho. |
| Banca avaliadora e instituição | Avaliam a aderência ao programa pedagógico do curso e a qualidade da engenharia aplicada. |

**Perfil do usuário-alvo:** adulto, falante de português do Brasil, que interage por voz em um ambiente sem ruído excessivo. É identificado pela sessão (autenticação simulada no protótipo).

---

## 8. Estudo de caso

O domínio escolhido é um **sistema simplificado de empréstimos de uma biblioteca fictícia**, especificado no documento Especificação do Estudo de Caso v0.4. Ele serve para demonstrar o assistente, e não para construir um sistema de biblioteca completo.

- **Entidades:** livro (título, com quantidade de exemplares), usuário e empréstimo.
- **Operações, expostas como ferramentas (uma por operação):** consultar livros (incluindo a disponibilidade), consultar os empréstimos do usuário, registrar empréstimo e registrar devolução. As duas últimas alteram o estado e exigem confirmação do usuário.
- **Regras de negócio:** prazo de 14 dias; até 3 empréstimos ativos por usuário; carência de 14 dias após a devolução para pegar o mesmo título; no máximo um empréstimo ativo por título; devolução em atraso aceita, sem multa.
- **Identidade:** o usuário vem da sessão e nunca é informado pela fala nem gerado pelo LLM; cada usuário só acessa os próprios dados.

---

## 9. Escopo

### 9.1 Incluído

- entrada e saída de voz em português do Brasil, com tratamento de falas não compreendidas;
- interpretação de linguagem natural e gerenciamento do contexto conversacional;
- extração de parâmetros, pedido de informações ausentes e resolução de ambiguidades;
- seleção de ferramentas, geração e validação de argumentos e execução controlada;
- tratamento de resultados, recusas por regra de negócio, falhas e resultados inconclusivos;
- confirmação, correção e cancelamento de operações, e encerramento da conversa;
- registro estruturado dos eventos de cada turno;
- verificação por casos de teste e cenários conversacionais.

### 9.2 Fora do escopo

- treinamento de um LLM próprio ou de modelos de reconhecimento e síntese de fala;
- sistemas multiagente e mecanismos avançados de autonomia;
- processamento multimodal além da voz e reconhecimento de emoções;
- sistema de biblioteca completo (cadastro de livros e usuários, reservas, renovação, multas, área administrativa e autenticação real);
- comparação exaustiva entre LLMs;
- avaliação experimental sistemática com métricas e análise comparativa (seção 12).

---

## 10. Requisitos de alto nível

Os requisitos estão especificados, com critérios de aceitação, no documento Requisitos do Sistema v2.2, que substitui a lista da versão 1.1 deste documento. O mapeamento entre a numeração antiga e a atual está na seção 6.2 daquele documento.

| ID | Requisito funcional | Prioridade |
|---|---|---|
| RF01 | Receber e transcrever a entrada de voz | Must |
| RF02 | Interpretar a solicitação | Must |
| RF03 | Gerenciar o contexto conversacional | Must |
| RF04 | Gerenciar as informações necessárias à tarefa | Must |
| RF05 | Selecionar a ferramenta | Must |
| RF06 | Preparar e validar a chamada | Must |
| RF07 | Executar ferramentas autorizadas | Must |
| RF08 | Processar os resultados das ferramentas | Must |
| RF09 | Tratar falhas e recuperar a interação | Must |
| RF10 | Gerenciar o controle da interação | Must |
| RF11 | Gerar a resposta textual | Must |
| RF12 | Entregar a resposta por voz | Must |
| RF13 | Tratar a incerteza do reconhecimento de fala | Should |
| RF14 | Controlar a saída de voz | Should e Could |

**Requisitos não funcionais:** desacoplamento do domínio (RNF01), substituição de provedores (RNF02), observabilidade (RNF03), fidelidade ao resultado (RNF04), regras de negócio no domínio (RNF05), restrição de acesso (RNF06), desempenho (RNF07), concisão das respostas (RNF08), resiliência a falhas externas (RNF09), privacidade (RNF10), idioma português do Brasil (RNF11) e testabilidade (RNF12).

---

## 11. Princípios de projeto

Os princípios abaixo vêm da literatura e orientam os requisitos.

| Princípio | Descrição | Requisitos |
|---|---|---|
| Contexto | Preservar informações entre turnos para interpretar referências e dar continuidade às tarefas. | RF03 |
| Preenchimento de parâmetros | Aceitar vários parâmetros em uma fala e pedir apenas os que faltam. | RF04 |
| Tratamento de ambiguidades | Não executar operações sem informação suficiente para determinar a intenção e a entidade. | RF04, RF05 |
| Feedback | Distinguir sucesso, ausência de dados, recusa, falha, pedido de informação e pedido de confirmação. | RF08, RF11, RNF04 |
| Recuperação de erros | Tratar erros como recuperáveis sempre que possível, sem reiniciar a tarefa. | RF09, RF13 |
| Controle do usuário | Permitir confirmar, corrigir, cancelar, interromper, pedir repetição e encerrar. | RF10, RF14 |
| Carga cognitiva | Respostas curtas, com poucos itens por vez. | RNF08 |
| Uso de ferramentas | Interação com o domínio apenas por ferramentas explícitas, observáveis e verificáveis. | RF05 a RF07, RNF03, RNF06 |
| Desacoplamento | Núcleo independente do domínio, permitindo trocar ou ampliar as ferramentas. | RNF01 |

---

## 12. Verificação e trabalhos futuros

O escopo principal concentra-se em **projetar e implementar** a solução. A verificação usa como critério os requisitos e os casos de uso:

- os **casos de teste** (CT-01 a CT-18) verificam as ferramentas e as regras do domínio;
- os **cenários conversacionais** (CC-01 a CC-29) verificam o comportamento do assistente em diálogos de vários turnos;
- cada cenário tem resultado esperado definido antes da execução e é executado mais de uma vez, dada a variabilidade do LLM (RNF12).

**Limitações assumidas:** a verificação usa cenários controlados e dados fictícios, sem testes com usuários reais.

**Trabalhos futuros:**

- avaliação experimental com métricas da literatura: taxa de sucesso da tarefa, precisão na seleção de ferramentas e de argumentos, retenção de contexto, resolução de ambiguidades, taxa de recuperação, turnos por tarefa e latência por etapa;
- teste de usabilidade com usuários reais;
- exibição paginada dos resultados em interface gráfica, para que o usuário não precise memorizar o que foi lido em voz;
- aplicação do núcleo a outros domínios e comparação entre LLMs e mecanismos de integração.

A instrumentação prevista (RNF03) já registra os dados necessários para essa avaliação, que não depende de mudanças na arquitetura.

---

## 13. Restrições e riscos

As restrições e premissas técnicas estão na seção 5 dos Requisitos do Sistema. Do ponto de vista do projeto, acrescentam-se:

- o trabalho é desenvolvido por uma única pessoa, no prazo do TCC;
- os serviços externos (LLM, reconhecimento e síntese de fala) devem ter custo compatível com o projeto e suportar português do Brasil.

| Risco | Prob. | Impacto | Mitigação |
|---|---|---|---|
| Interpretação ou seleção incorreta de ferramenta pelo LLM | Média | Alto | Descrições claras das ferramentas, validação pelo Orquestrador e cenários com várias formulações. |
| Argumentos inválidos ou ferramenta inexistente | Média | Alto | Registro fechado de ferramentas e validação do contrato antes da execução. |
| Resposta que afirma sucesso inexistente | Média | Alto | Resultados padronizados por status e verificação de fidelidade da resposta. |
| Erros de reconhecimento de fala (títulos, nomes, datas) | Alta | Médio | Confirmação antes das escritas, tratamento de baixa confiança e busca tolerante a variações. |
| Variabilidade do LLM entre execuções | Alta | Médio | Execução repetida dos cenários e controle determinístico das decisões críticas. |
| Perda de contexto | Média | Médio | Contexto e estado da tarefa explícitos e cenários de vários turnos. |
| Latência elevada | Média | Médio | Medição por etapa e tempos-limite. |
| Falha, custo ou indisponibilidade de serviços externos | Média | Médio | Acesso por portas substituíveis, simulação nos testes e tratamento de falhas. |
| Exposição de dados pessoais | Baixa | Médio | Dados fictícios, sem armazenamento de áudio e credenciais fora do código. |
| Crescimento do escopo e prazo | Média | Alto | Prioridades MoSCoW, estudo de caso mínimo e plano de iterações. |

---

## 14. Artefatos do projeto

| Artefato | Situação |
|---|---|
| Documento de Visão | Versão 1.2 (este documento) |
| Requisitos do Sistema | Versão 2.2 |
| Especificação do Estudo de Caso (inclui casos de teste e cenários conversacionais) | Versão 0.4 |
| Modelo de Arquitetura | Versão 1.3 |
| Especificação dos Casos de Uso (fluxos principal, alternativos e de exceção) | A elaborar |
| Plano de iterações e cronograma | A elaborar |
| Projeto detalhado (tecnologias e formatos concretos dos contratos) | A elaborar |
| Relatório de verificação | Após a implementação |

As decisões tecnológicas (modelo de linguagem, mecanismo de integração de ferramentas e provedores de fala) são tomadas no projeto detalhado, a partir dos requisitos e das restrições acima.

---

## 15. Rastreabilidade

```text
Literatura → Princípios → Requisitos → Casos de uso e estudo de caso
          → Arquitetura → Implementação → Casos de teste e cenários → Atendimento aos requisitos
```

Cada requisito aponta para os componentes que o atendem (Modelo de Arquitetura, seção 20) e para os casos de teste e cenários que o verificam (Requisitos do Sistema, seção 6.1). Alterações nos artefatos devem ser justificadas e preservar essas ligações.

---

## 16. Glossário

- **LLM (modelo de linguagem de grande escala):** modelo que interpreta e gera linguagem natural.
- **STT / TTS:** reconhecimento de fala (fala → texto) e síntese de voz (texto → fala).
- **Ferramenta (tool):** operação do domínio exposta ao assistente com contrato definido (parâmetros, resultado e erros).
- **Uso de ferramentas (tool use / tool calling):** capacidade do LLM de propor chamadas estruturadas a ferramentas.
- **Registro de ferramentas:** conjunto fechado das ferramentas que o assistente pode usar.
- **Orquestrador:** componente que valida, autoriza, exige confirmação e executa as chamadas propostas.
- **Turno:** uma fala do usuário e a resposta correspondente do assistente.
- **Tarefa:** objetivo do usuário que pode exigir vários turnos (por exemplo, pegar um livro emprestado).
- **Fidelidade ao resultado (grounding):** a resposta reflete apenas o que as ferramentas efetivamente retornaram.
- **Revelação progressiva (progressive disclosure):** apresentar informações em partes, em vez de tudo de uma vez.
- **MoSCoW:** classificação de prioridade (Must, Should, Could, Won't).

---

## 17. Referências de base

- Murad, C. (2023). *Meta-Analysis of Guidelines for Voice User Interface Design*.
- Fadhil, A. (2018). *Domain Specific Design Patterns: Designing For Conversational User Interfaces*.
- Park & Kim. (2024). *Method of interacting between humans and conversational voice agent systems*.
- Schick, T. et al. (2023). *Toolformer: Language Models Can Teach Themselves to Use Tools*.
- Li, M. et al. (2023). *API-Bank: A Comprehensive Benchmark for Tool-Augmented LLMs*.
- Patil, S. G. et al. (2024). *Gorilla: Large Language Model Connected with Massive APIs*.
- Yao, S. et al. (2023). *ReAct: Synergizing Reasoning and Acting in Language Models*.
- Hu, J. et al. (2026). *Agentic Tool Use in Large Language Models: A Survey*.

As referências completas, no padrão ABNT, e a análise de sua contribuição para os requisitos estão na documentação bibliográfica do projeto.

---

## 18. Histórico de versões

| Versão | Data | Descrição |
|---|---|---|
| 1.1 | 2026-09-15 | Visão consolidada após o refinamento inicial de escopo. |
| 1.2 | 2026-11-18 | Alinhamento com Requisitos v2.2, Estudo de Caso v0.4 e Arquitetura v1.3: objetivos agrupados; metodologia, posicionamento, estudo de caso e glossário incluídos; diagrama da solução redesenhado; stakeholders corrigidos; requisitos substituídos pela nova numeração; seções de avaliação reduzidas a verificação e trabalhos futuros; riscos revisados. |
