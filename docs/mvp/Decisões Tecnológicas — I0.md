# Decisões Tecnológicas — I0

Nov 28, 2026 · @Pedro

**Projeto:** TCC — Assistente Conversacional por Voz para Interação com Sistemas de Informação

**Versão:** 0.2 | **Status:** Em elaboração, a validar na prova de conceito da I0

A implementação usa Java com Spring Boot e Spring AI, com a OpenAI como primeiro provedor de LLM, STT e TTS. As decisões são provisórias até o critério de saída da I0 e podem ser revistas na S2, conforme o Plano de Iterações.

## 1. Contexto

Este documento registra as decisões tecnológicas da iteração I0 (S1, 28/11 a 06/12/2026): linguagem, LLM, mecanismo de tool calling, STT e TTS. Ele parte da Arquitetura v1.3, dos Requisitos v2.2, do Estudo de Caso v0.4 e do Plano de Iterações v0.2.

As restrições que mais pesaram foram: um único desenvolvedor, de 165 a 215 horas no total, interação em português do Brasil e uso do LLM real só nas execuções de fechamento, para controlar custo.

## 2. Resumo das decisões

| ID | Tema | Decisão | Alternativa de reserva |
| --- | --- | --- | --- |
| DT01 | Linguagem e plataforma | Java 25 + Spring Boot 4 | Python |
| DT02 | Integração com IA | Spring AI 2.0, versão fixada durante todo o projeto | SDK oficial do provedor em Java |
| DT03 | Provedor de LLM | OpenAI, começando pelo modelo mini | Modelo maior da OpenAI; Anthropic, Google ou Ollama via Spring AI |
| DT04 | Mecanismo de tool calling | Loop controlado pela aplicação (ChatModel + ToolCallingManager), conduzido pelo Orquestrador | ToolCallingAdvisor do ChatClient |
| DT05 | STT | OpenAI, começando pelo gpt-4o-mini-transcribe, via TranscriptionModel | gpt-4o-transcribe; Azure OpenAI via Spring AI; Deepgram com adaptador próprio |
| DT06 | TTS | OpenAI TTS via TextToSpeechModel (voz a definir) | ElevenLabs via Spring AI; Azure Speech com adaptador próprio |
| DT07 | Isolamento do framework | Tipos do Spring AI só nos adaptadores das portas | — |
| DT08 | Captura e reprodução de áudio | Interface web, que envia o áudio ao backend Spring e toca a resposta | Aplicação desktop em Java ou linha de comando |

## 3. Detalhamento

### DT01 — Java + Spring Boot

- **Justificativa:** é a stack principal do desenvolvedor. Com um só desenvolvedor e horas limitadas, a familiaridade reduz o tempo gasto com o ecossistema e o direciona para orquestração, confirmação e fidelidade. A tipagem forte ajuda nos contratos das ferramentas, e o ecossistema de testes do Spring serve ao executor de cenários e à base restaurável da I1.
- **Alternativas consideradas:** Python (SDKs oficiais de todos os provedores e opções locais como faster-whisper e Piper) e TypeScript (tipagem forte e interface web com microfone). As duas são conhecidas pelo desenvolvedor, mas não são a stack principal.
- **Consequências:** há menos exemplos de voz e menos opções locais em Java. A captura de áudio pode ficar em uma interface separada (ver seção 6).

### DT02 — Spring AI em versão fixada

- **Justificativa:** oferece ChatClient, tool calling, transcrição e TTS com interfaces portáveis, que funcionam como adaptadores das portas da arquitetura. A troca de provedor fica, em boa parte, na configuração ([Spring AI](https://spring.io/projects/spring-ai)).
- **Consequências:** a versão 2.0 reformulou o tool calling e removeu o loop interno de cada ChatModel e a opção internalToolExecutionEnabled ([Spring AI 2.0.0-RC1](https://spring.io/blog/2026/06/06/spring-ai-2-0-0-RC1-available-now/)). Material sobre a 1.x não se aplica. A versão escolhida é fixada na I0 e não é atualizada durante as iterações.

### DT03 — OpenAI como primeiro provedor de LLM

- **Justificativa:** function calling maduro e o mesmo provedor para LLM, STT e TTS, o que reduz a integração na I0. O custo de um modelo pequeno no volume do TCC é baixo.
- **Alternativas consideradas:** Google Gemini (barato, mas com aumento de preços previsto até janeiro de 2027), Anthropic Claude e modelos abertos locais via Ollama (sem custo por chamada, mas com mais risco de errar ferramenta e argumentos em pt-BR).
- **Consequências:** dependência de um único fornecedor, mitigada pela porta de linguagem. Outros provedores são testados se houver tempo ou se a prova de conceito reprovar.

### DT04 — Loop de tool calling controlado pela aplicação

- **Justificativa:** o Orquestrador da Arquitetura v1.3 valida argumentos, impõe a confirmação e registra eventos antes de executar. A documentação do Spring AI prevê esse uso para orquestradores que controlam o próprio loop ([ChatModel Tool Calling](https://docs.spring.io/spring-ai/reference/2.1-SNAPSHOT/api/tools/chatmodel-tool-calling.html)).
- **Alternativa descartada:** ToolCallingAdvisor automático, que executa as ferramentas sem passar pelas decisões do Orquestrador.
- **Consequências:** a confirmação nativa do Spring AI, disponível só a partir da 2.1.0 ([Tool Call Confirmation](https://docs.spring.io/spring-ai/reference/2.1-SNAPSHOT/api/tools/tool-call-confirmation.html)), não é usada. A confirmação continua no Orquestrador (I3), independente do framework.

### DT05 — STT da OpenAI

- **Justificativa:** o gpt-4o-transcribe teve a menor taxa de erro de palavras no benchmark da AIMultiple, à frente de Deepgram Nova-3 e Whisper-large-v3 ([AIMultiple](https://aimultiple.com/speech-to-text)). O modelo aceita prompt, o que pode ajudar no reconhecimento dos títulos de livros. O Spring AI oferece transcrição com OpenAI e Azure OpenAI ([Audio Models](https://docs.spring.io/spring-ai/reference/2.0-SNAPSHOT/api/audio.html)).
- **Consequências:** não há streaming nativo, o que pesa na latência (RNF07) e na interrupção (RF14 CA2). Provedores como Deepgram exigem adaptador próprio.

### DT06 — TTS da OpenAI

- **Justificativa:** mesmo provedor e integração simples pelo TextToSpeechModel. RF12 exige que o assistente fale, não uma voz específica.
- **Consequências:** as vozes são multilíngues e podem soar menos naturais em pt-BR que vozes nativas, e há pouco controle de pronúncia de datas e números. O Spring AI também oferece ElevenLabs; Azure Speech e Google exigem adaptador próprio.

### DT07 — Spring AI restrito aos adaptadores

- **Justificativa:** o Núcleo, o Orquestrador e os Gerenciadores conversam apenas com as portas da arquitetura. Isso mantém a porta de linguagem simulada simples para a regressão e limita o efeito de uma troca de framework ou de provedor.

### DT08 — Interface web para o áudio

- **Justificativa:** o navegador captura o microfone e toca áudio sem dependências de áudio em Java. O backend Spring recebe o áudio e devolve a resposta falada pelas portas de STT e TTS.
- **Consequências:** a interface web é um componente a mais a construir na I5; ela fica restrita à captura, à reprodução e à exibição da conversa, sem regras do assistente.

## 4. Validação na prova de conceito

As decisões são confirmadas se a prova de conceito atender a todos os itens abaixo, cada um em 3 execuções com o LLM real.

| Item | Verificação | Decisões |
| --- | --- | --- |
| V1 | O LLM escolhe a ferramenta certa e gera argumentos válidos para as falas de CC-01, CC-04, CC-15 e CC-16 | DT03, DT04 |
| V2 | Quando o Orquestrador recusa ou cancela uma chamada de ferramenta, o LLM não repete o pedido em loop | DT02, DT04 |
| V3 | O STT transcreve os títulos da base de testes, com e sem o prompt de vocabulário passado pelo Spring AI | DT05 |
| V4 | O TTS gera áudio compreensível em pt-BR para respostas com datas e números | DT06 |
| V5 | A versão fixada do Spring AI é compatível com a versão do Spring Boot usada no projeto | DT01, DT02 |

**Troca de provedor na S2.** Se V1 ou V2 falhar, testa-se outro provedor de LLM pela configuração do Spring AI. Se V3 falhar, testa-se o outro modelo de transcrição da OpenAI e depois um provedor com adaptador próprio. Se V4 falhar, troca-se o TTS por ElevenLabs ou Azure Speech. A I1 não depende do LLM e segue em paralelo.

## 5. Riscos

| Risco | Efeito | Resposta |
| --- | --- | --- |
| API do Spring AI mudou recentemente (1.x para 2.0) | Tutoriais e exemplos desatualizados levam a código que não compila | Usar só a documentação da versão fixada; não atualizar durante as iterações |
| LLM repete o pedido de ferramenta após recusa ou cancelamento | Quebra os cenários de cancelamento e correção da I3 | Testar em V2; ajustar a mensagem de retorno da ferramenta e as instruções do modelo |
| Abstração portável esconde recursos do provedor | Perde-se o prompt de vocabulário do STT | Testar em V3; se faltar, usar as opções específicas do provedor no adaptador |
| Poucos provedores de voz no Spring AI | Trocar o STT ou o TTS exige adaptador próprio | As portas de STT e TTS isolam a troca; prever o esforço na S2 |
| STT sem streaming | Latência maior e interrupção (RF14 CA2) mais difícil | Aceito no MVP; RF14 CA2 é Could |
| Tudo concentrado na OpenAI | Uma falha ou mudança de preço afeta as três funções | Porta de linguagem simulada no dia a dia; alternativas de reserva da seção 2 |

## 6. Pontos em aberto

- [x] Q-T1: qual versão do Spring AI fixar e com qual Spring Boot?

  Resolvido: Spring AI 2.0 com Spring Boot 4 e Java 25 (DT01 e DT02).
- [x] Q-T2: qual modelo da OpenAI usar no LLM e na transcrição?

  Resolvido: começar pelos modelos mini (DT03 e DT05).
- [x] Q-T3: como capturar o áudio do microfone e tocar a resposta?

  Resolvido: interface web (DT08).
- [ ] Q-T4: qual voz do OpenAI TTS usar nos cenários?

## 7. Histórico de versões

| Versão | Data | Descrição |
| --- | --- | --- |
| 0.1 | 2026-11-28 | Versão inicial, com as decisões DT01 a DT07, os itens de validação V1 a V5 e os pontos em aberto Q-T1 a Q-T4. |
| 0.2 | 2026-11-28 | Q-T1 a Q-T3 resolvidos: Spring AI 2.0 com Spring Boot 4 e Java 25, modelos mini da OpenAI no LLM e no STT, e interface web para o áudio (nova DT08). Q-T4 segue em aberto. |
