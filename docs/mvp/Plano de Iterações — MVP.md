# Plano de Iterações — MVP

**Projeto:** TCC — Assistente Conversacional por Voz para Interação com Sistemas de Informação

**Versão:** 0.2 | **Status:** Em elaboração | **Data:** 2026-11-28

O MVP, formado por todos os requisitos Must, fica pronto ao fim da semana 7 (17/01/2027), em seis iterações de fatias verticais. As semanas 8 e 9 ficam para estabilização, verificação e folga antes da entrega, em 29/01/2027.

## 1. Objetivo e premissas

O plano organiza a implementação em **fatias verticais**: cada iteração entrega um comportamento completo, do domínio à resposta, verificado pelos cenários do estudo de caso, em vez de construir uma camada por vez. Ele parte da Visão v1.2, dos Requisitos v2.2, do Estudo de Caso v0.4 e da Arquitetura v1.3.

Premissas:

- período de 28/11/2026 a 29/01/2027, em 9 semanas (S1 a S9): a S1 vai do sábado, 28/11, até 06/12, e a entrega é ao fim da S9;
- capacidade de 20 a 25 horas por semana, com 5 a 7 horas a menos nas semanas de Natal (S4) e Ano Novo (S5): cerca de 165 a 215 horas no total;
- um único desenvolvedor;
- os demais artefatos da qualificação são produzidos fora deste plano;
- as fatias são construídas primeiro com entrada em texto, com LLM e domínio reais; a voz entra na I5 (RNF12);
- a especificação de cada caso de uso é escrita junto com a fatia que o implementa.

## 2. Definição do MVP

O MVP é o conjunto dos requisitos **Must** do documento de Requisitos v2.2. Os requisitos Should e Could entram se o prazo permitir.

| Prioridade | Requisitos | Iterações |
| --- | --- | --- |
| Must (MVP) | RF01 a RF12; RNF01 a RNF06, RNF09, RNF11 e RNF12 | I1 a I5 |
| Should | RF13; RF14 CA1 (repetir); RNF07 (desempenho), RNF08 (concisão) e RNF10 (privacidade) | I5 e I6 |
| Could | RF14 CA2 (interrupção) e CA3 (silêncio) | I6, se houver folga |

**Linha de corte.** Se a I4 não estiver concluída ao fim da S6, a I5 se reduz ao mínimo de voz exigido pelo MVP (RF01 e RF12: transcrever e falar), e RF13 e RF14 passam a trabalhos futuros. O núcleo em texto (I1 a I4) tem prioridade sobre a voz porque concentra a maior parte dos requisitos e é verificável sem a camada de fala.

## 3. Cronograma

![Cronograma](cronograma.png)

As fatias seguem em sequência. A I3, a maior delas, ocupa as semanas de Natal e Ano Novo, quando a capacidade cai de 5 a 7 horas. Os marcos indicam o núcleo em texto completo (fim da S5), o MVP com voz (fim da S7) e a entrega (fim da S9).

## 4. Iterações

### I0 — Preparação e prova de conceito (S1, 28/11 a 06/12)

- **Objetivo:** escolher as tecnologias e confirmar que funcionam em português do Brasil antes de construir sobre elas.
- **Entregas:** decisões tecnológicas registradas (linguagem, LLM, mecanismo de tool calling, STT e TTS); prova de conceito com as 4 ferramentas descritas para o LLM; repositório com uma pasta por componente da arquitetura.
- **Critério de saída:** o LLM escolhe a ferramenta certa e gera argumentos válidos para as falas de CC-01, CC-04, CC-15 e CC-16, e o STT transcreve os títulos da base de testes. Se não, troca-se o provedor na S2.
- **Requisitos de base:** RNF02 e RNF11.

### I1 — Domínio e base de verificação (S2, 07 a 13/12)

- **Objetivo:** ter o sistema de domínio e a estrutura de testes prontos antes do assistente.
- **Entregas:** API da biblioteca com as 4 operações, as regras RN01 a RN08 e o catálogo de erros; base de testes restaurável, com data de referência fixável; executor de cenários com entrada em texto; Registro de Eventos com identificadores de turno, tarefa e solicitação.
- **Requisitos:** RNF03, RNF05 e RNF12.
- **Verificação:** equivalentes de CT-01 a CT-16 executados diretamente na API.

### I2 — Fatia 1: consultas de ponta a ponta (S3, 14 a 20/12)

- **Objetivo:** o usuário pergunta em texto e recebe a resposta correta, vinda do domínio.
- **Entregas:** Núcleo (interpretação e geração de resposta) com a porta de linguagem e sua versão simulada; Gerenciador de Contexto (conversa e sessão); Gerenciador de Tarefa (parâmetros faltantes); Registro de ferramentas; Orquestrador (validação e identidade da sessão); Adaptador; ferramentas consultar\_livros e consultar\_emprestimos; especificação de UC01 a UC03.
- **Requisitos:** RF02 a RF08 e RF11; RNF01, RNF02 e RNF06.
- **Verificação:** CC-01, CC-03, CC-06, CC-15, CC-18 e CC-19; CT-01 a CT-06 e CT-16 pelas ferramentas.

### I3 — Fatia 2: operações de escrita com confirmação (S4 e S5, 21/12 a 03/01, Natal e Ano Novo)

- **Objetivo:** emprestar e devolver com confirmação, correção, cancelamento e recusas por regra de negócio.
- **Entregas:** ferramentas registrar\_emprestimo e registrar\_devolucao; máquina de estados da tarefa; confirmação imposta pelo Orquestrador; correção, cancelamento, mudança de assunto e encerramento; tratamento do status REJECTED; especificação de UC04 e UC05.
- **Requisitos:** RF04 (ambiguidade até a escolha do candidato), RF08 CA3, RF09 CA4 e CA5, RF10 e RF11 CA3.
- **Verificação:** CC-02, CC-04, CC-05, CC-07 a CC-14, CC-16, CC-17, CC-20, CC-28 e CC-29; CT-07 a CT-15.
- **Marco:** núcleo em texto completo nos caminhos normais.

### I4 — Fatia 3: falhas, recuperação e fidelidade (S6, 04 a 10/01)

- **Objetivo:** o assistente nunca afirma um resultado que não ocorreu.
- **Entregas:** tempos-limite; tratamento de EXECUTION\_ERROR e INCONCLUSIVE; verificação de estado após resultado inconclusivo; guarda de fidelidade da resposta; injeção de falhas no domínio para os testes.
- **Requisitos:** RF07 CA3, RF09 CA1 a CA3, RNF04 e RNF09.
- **Verificação:** CC-21 e CC-22; CT-17 e CT-18; regressão de I2 e I3.

### I5 — Fatia 4: voz (S7, 11 a 17/01)

- **Objetivo:** a mesma conversa, agora falada.
- **Entregas:** Interface Conversacional com as portas de STT e TTS; datas e números falados naturalmente; tratamento de falas não compreendidas e de baixa confiança; repetição da última resposta; áudio não armazenado.
- **Requisitos:** RF01, RF12 e RNF11 (Must); RF13, RF14 CA1 e RNF10 (Should).
- **Verificação:** CC-23 a CC-25; CC-04, CC-13, CC-15 e CC-16 repetidos por voz (datas faladas).
- **Marco:** MVP com voz.

### I6 — Estabilização e verificação (S8, 18 a 24/01)

- **Objetivo:** confirmar o atendimento aos requisitos e corrigir o que falhar.
- **Entregas:** execução completa dos casos de teste e cenários, cada um 3 vezes; medição de latência por etapa e conferência da concisão; correções; relatório de verificação; RF14 CA2 e CA3 (Could), se houver folga.
- **Requisitos:** RNF07, RNF08 e RNF12; CC-26 e CC-27, se os Could entrarem.

### Entrega da qualificação (S9, 25 a 29/01)

- atualizar Visão, Requisitos, Estudo de Caso e Arquitetura com o que mudou na implementação, e registrar o projeto detalhado (tecnologias e formatos concretos dos contratos);
- consolidar o relatório de verificação;
- usar o restante da semana como folga para correções e entregar até 29/01/2027.

## 5. Critério de pronto

Uma iteração está pronta quando:

- os casos de teste e cenários da iteração passam em 3 execuções seguidas com o LLM real;
- os cenários das iterações anteriores continuam passando (regressão automatizada, com a porta de linguagem simulada no dia a dia e o LLM real no fechamento);
- os eventos registrados permitem reconstruir cada turno dos cenários;
- os documentos afetados estão atualizados, com as mudanças registradas no histórico de versões.

Ao fim de cada iteração, uma nota curta (o que foi entregue, o que ficou pendente e o que muda no plano) serve para acompanhar o andamento com o orientador.

## 6. Riscos do cronograma

| Risco | Efeito no plano | Resposta |
| --- | --- | --- |
| A prova de conceito reprova o LLM ou o STT em português | A I0 não fecha | Trocar de provedor na S2; a I1 não depende do LLM e segue em paralelo. |
| Atraso acumulado até a S6 | I5 e I6 ficam apertadas | Aplicar a linha de corte (seção 2). |
| Cenários instáveis pela variabilidade do LLM | O critério de pronto não é atingido | Ajustar as descrições das ferramentas e as instruções do modelo, manter as decisões críticas no software e registrar a instabilidade restante como limitação. |
| Custo de uso das APIs | Limita o número de execuções | Usar a porta simulada no desenvolvimento e o LLM real só nas execuções de fechamento. |
| Natal e Ano Novo (S4 e S5) | 5 a 7 horas a menos por semana | A I3, a maior fatia, tem as duas semanas; nenhum marco cai no meio delas. |
| Trabalho em paralelo nos demais artefatos da qualificação | Menos horas para o plano | A S9 não tem iteração nova e serve de folga; se faltar tempo antes, aplicar a linha de corte. |

## 7. Histórico de versões

| Versão | Data | Descrição |
| --- | --- | --- |
| 0.1 | 2026-11-20 | Versão inicial. |
| 0.2 | 2026-11-28 | Entrega adiada para 29/01/2027 e início em 28/11; cronograma deslocado, com a I3 nas duas semanas de Natal e Ano Novo e a I4 em uma semana; capacidade semanal registrada; pontos Q-P1 a Q-P4 resolvidos. |
