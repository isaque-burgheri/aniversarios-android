# Aniversários Android

Widget de aniversários com cadastro local e idade em anos, meses e dias.

## Visual do widget

<img src="docs/images/widget-exemplo.jpg" alt="Widget Aniversários na tela inicial do Android, com painel translúcido e idades em anos, meses e dias" width="320" />

## Versão 1.3
Cada pessoa mostra quantos dias faltam para o próximo aniversário ("Faltam N dias", "Amanhã" ou "🎂 Hoje é o aniversário!").
O próximo aniversário (ou os empatados) fica com o cartão destacado e, no dia, o destaque é dourado.
Uma linha sob o título resume quem é o próximo, mesmo que ele esteja fora da área visível da lista. Quem nasceu em 29/02 comemora em 28/02 nos anos não bissextos.

## Versão 1.2
O botão central do rodapé alterna entre **Idade** (mais velhos primeiro) e **Data** (mês e dia, de janeiro a dezembro, ignorando o ano de nascimento).
O texto indica a ordem atual. A escolha fica salva e vale para todos os widgets, inclusive após atualizar ou reiniciar o aparelho. O padrão é mais velhos primeiro.
Os cadastros não são reordenados nem alterados; a ordenação afeta a exibição no widget.

## Versão 1.1
Todos os aniversários aparecem em uma lista única com rolagem vertical dentro do widget, sem paginação.
O cabeçalho e os botões Cadastrar e Atualizar ficam fixos. O visual translúcido foi mantido.
O identificador do aplicativo e os dados locais continuam iguais aos da versão 1.0.

## Baixar o APK
Abra **Actions → Gerar APK → execução concluída → Artifacts → Aniversarios-APK**. Extraia o ZIP e instale o APK no Android 8 ou superior.

Para gerar novamente, use **Run workflow**. Novos commits em main também iniciam a compilação.

A partir da versão 1.3 o APK é assinado com uma chave fixa (`app/debug.keystore`), então os próximos APKs instalam por cima do anterior sem perder os cadastros. APKs anteriores à 1.3 usavam chaves diferentes por build: para sair deles é preciso desinstalar uma vez (apaga os dados).

O painel é translúcido, sem desfoque real do papel de parede. O widget solicita atualização a cada 30 minutos, sujeita à economia de bateria do Android.
