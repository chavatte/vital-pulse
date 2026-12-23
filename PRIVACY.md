# Política de Privacidade — Vital Pulse / PulsoVital

Última atualização: 2026-12-21 (rascunho para revisão do autor antes da publicação)

## Resumo

O Vital Pulse registra aferições de pressão arterial informadas por você. Dados de saúde são **dados pessoais sensíveis** nos termos da LGPD (Lei nº 13.709/2018, art. 5º, II) e são tratados apenas para o funcionamento do aplicativo.

## O que é coletado

- Aferições que você registra: pressão sistólica/diastólica, pulso, data/hora e observações livres.
- Na build `full`: e-mail e identificador de conta do Firebase Authentication, para login e sincronização.
- Nenhum dado de localização, contatos, publicidade ou analytics de terceiros é coletado pelo aplicativo.

## Onde os dados ficam

- **Build `full`:** sincronizados no Google Firebase (Firestore), vinculados à sua conta, com regras de segurança que restringem leitura/escrita ao próprio usuário autenticado (`firestore.rules`).

## Retenção e exclusão

- Os dados permanecem enquanto você mantiver a conta/registros.
- Você pode apagar aferições individuais no app e solicitar a exclusão completa da conta e dos dados sincronizados pelo canal de contato abaixo.
- Desinstalar o aplicativo apaga os dados locais, salvo backup do sistema feito por você e os dados sincronizados na sua conta.

## Compartilhamento

Não vendemos nem compartilhamos seus dados com terceiros para publicidade. Na build `full`, o Google atua como operador de infraestrutura (Firebase), conforme os termos do serviço.

## Aviso não-médico

O Vital Pulse **não é um dispositivo médico**, não realiza diagnóstico e não substitui avaliação profissional. Classificações e alertas são informativos. Em emergência, ligue 192 (SAMU) ou procure atendimento imediato.

## Seus direitos (LGPD)

Você pode solicitar acesso, correção, portabilidade e exclusão dos seus dados pessoais pelo contato: portfólio https://home.chavatte.dpdns.org/ (canal oficial do autor).

## Alterações

Mudanças relevantes nesta política serão registradas no CHANGELOG e nesta página, com nova data de atualização.
