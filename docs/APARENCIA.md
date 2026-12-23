# FoodSystem — Design system operacional

## Direção visual
Interface de gestão leve, profissional e contemporânea, predominantemente clara.
A identidade deve ser própria: **não usar verde como cor de marca ou ação principal**.
Priorizar hierarquia clara, contraste, bordas discretas e densidade confortável para uso diário.

## Tokens
| Token | Cor | Uso |
|---|---|---|
| Navegação | #192C45 | Barra lateral e elementos de marca |
| Seleção | #304763 | Seção selecionada |
| Ação | #B85C23 | Botões primários (cobre/laranja queimado) |
| Acento | #D47839 | Ícone de marca e pequenos detalhes |
| Fundo | #F5F4F0 | Área de trabalho |
| Superfície | #FFFFFF | Painéis, formulários e tabelas |
| Texto | #202936 | Texto principal |
| Texto secundário | #69717D | Rótulos e metadados |
| Borda | #DEDFDC | Separação de superfícies |

## Padrões
- Tipografia: Inter se disponível; fallback Segoe UI/Arial. Base 14px, títulos 24–26px.
- Botões compactos (32–40px), nomes objetivos, ações primárias em cobre.
- Espaçamento baseado em 4px; bordas de 1px; 6–12px de raio; sombras reservadas a modais.
- Menu lateral azul-marinho, área de conteúdo clara. Não aplicar tema escuro integral.
- Tabela densa com cabeçalho distinguível, pesquisa, paginação, preços alinhados à direita e números tabulares.
- Criação/edição de produtos em modal, com Cancelar e Salvar; não espalhar formulários pelo grid.
- Cardápio em cartões e filtros por categoria; sem imagens decorativas ou de terceiros sem necessidade.
- PDV em duas colunas: seleção de itens e venda atual. Total e ação de finalizar próximos; atalhos F2 (novo produto), F9 (finalizar), Esc (fechar editor).
- Estados: neutro/azul para informação e confirmação; terracota/vermelho para erro; não depender só de cores.
- Usar rótulos acessíveis, foco visível, controles com texto legível e layouts responsivos.
- Evoluir para Angular Material/CDK caso a complexidade de acessibilidade, foco de diálogos e componentes justifique; não alterar tokens por tela.

## Critérios de aceite
Sem verde de marca, sem fontes excessivamente grandes, sem elementos decorativos inúteis.
Manter as telas coerentes, compactas e legíveis em desktop e tablet.
O fluxo de venda deve evitar rolagem desnecessária e mostrar subtotal/total e forma de pagamento.
