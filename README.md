# Sistema de Custos para Impressão 3D

Projeto desenvolvido em **JavaFX** para calcular custos de impressão 3D com base em dados da impressora, material utilizado, tempo de impressão, energia, mão de obra, manutenção, margem de lucro e possíveis perdas por falha.

## Preview

<img src="img/preview.png" alt="Preview do Sistema de Custos para Impressão 3D" width="800">

## Sobre o projeto

O sistema permite simular o custo de um projeto de impressão 3D a partir de informações fornecidas pelo usuário.
A aplicação utiliza uma interface gráfica feita com **JavaFX**, permitindo selecionar impressoras, visualizar informações do modelo escolhido e calcular o custo final do projeto.

O projeto foi desenvolvido com foco em:

* Programação Orientada a Objetos;
* criação de interface gráfica com JavaFX;
* organização de classes;
* aplicação de fórmulas matemáticas;
* manipulação de eventos;
* exibição de imagens na interface.

## Funcionalidades

* Seleção de impressora 3D por meio de um `ComboBox`;
* exibição da imagem da impressora selecionada;
* cadastro das informações do projeto de impressão;
* cálculo do custo de material;
* cálculo do custo de energia elétrica;
* cálculo de mão de obra;
* cálculo do custo de uso da máquina;
* cálculo de manutenção;
* consideração de desperdício ou falha de impressão;
* aplicação opcional de margem de lucro;
* exibição do custo total do projeto;
* sugestão de valor de venda.

## Tecnologias utilizadas

* Java
* JavaFX
* Programação Orientada a Objetos

## Estrutura principal do projeto

O projeto foi organizado com as seguintes classes principais:

| Classe              | Responsabilidade                                                               |
| ------------------- | ------------------------------------------------------------------------------ |
| `Impressora3D`      | Armazena dados da impressora, como modelo, preço, potência, imagem e descrição |
| `MaterialImpressao` | Armazena o tipo de material, densidade e custo por grama                       |
| `ProjetoImpressao`  | Armazena as informações do objeto que será impresso                            |
| `CalculadoraCusto`  | Realiza os cálculos de custo do sistema                                        |
| `MainApp`           | Controla a interface gráfica da aplicação                                      |

## Impressoras disponíveis

| Modelo       |       Preço | Potência |
| ------------ | ----------: | -------: |
| Ender 3      | R$ 1.500,00 |    350 W |
| Creality K1  | R$ 3.500,00 |    500 W |
| Bambu Lab A1 | R$ 4.200,00 |    400 W |

## Materiais disponíveis

| Material            | Densidade | Custo por grama |
| ------------------- | --------- | --------------: |
| PLA baixa densidade | Baixa     |         R$ 0,08 |
| PLA média densidade | Média     |         R$ 0,12 |
| PLA alta densidade  | Alta      |         R$ 0,18 |

## Fórmulas utilizadas

### Custo do material

```txt
custo_material = gramas_utilizadas × custo_por_grama
```

### Custo de energia

```txt
energia_kwh = (potencia_watts / 1000) × horas_impressao
custo_energia = energia_kwh × valor_kwh
```

### Custo de mão de obra

```txt
custo_mao_obra = horas_trabalho × valor_hora
```

### Custo da máquina por hora

```txt
horas_totais = 2 anos × 365 dias × horas de uso por dia
custo_maquina_por_hora = preco_impressora / horas_totais
```

### Taxa de falha

```txt
material_real = material_previsto × 1.10
```

### Margem de lucro

```txt
valor_venda = custo_total × 1.30
```

### Custo total

```txt
custo_total = custo_material + custo_maquina + custo_energia + custo_mao_obra + manutencao
```

## Exemplo de resultado

```txt
Projeto: suporte-celular.stl
Impressora: Ender 3
Material: PLA média densidade
Quantidade: 120 g
Tempo de impressão: 5 h

Custo do material: R$ 14,40
Custo da máquina: R$ 2,57
Custo de energia: R$ 1,05
Custo de mão de obra: R$ 20,00
Custo de manutenção: R$ 2,50

Custo total: R$ 40,52
Valor de venda sugerido: R$ 52,67
```

## Como executar

1. Clone este repositório:

```bash
git clone https://github.com/seu-usuario/nome-do-repositorio.git
```

2. Abra o projeto em uma IDE compatível com Java, como:

* IntelliJ IDEA
* Eclipse
* VS Code com extensões Java

3. Configure o **JavaFX SDK**, caso ele não esteja configurado no ambiente.

4. Execute a classe principal:

```txt
MainApp.java
```

## Conceitos trabalhados

* Classes e objetos;
* encapsulamento;
* métodos;
* atributos;
* interface gráfica com JavaFX;
* `ComboBox`;
* `ImageView`;
* eventos de botão;
* cálculos matemáticos;
* organização de código;
* reutilização de código.

## Status do projeto

Projeto acadêmico em desenvolvimento.
