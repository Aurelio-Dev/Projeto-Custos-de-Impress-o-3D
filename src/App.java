import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class App extends Application {

    private Stage janela;

    private ComboBox<Impressora3D> comboImpressora;
    private ComboBox<MaterialImpressao> comboMaterial;
    private ComboBox<String> comboQualidade;

    private TextField txtArquivo;
    private TextField txtQuantidadeMaterial;
    private TextField txtPesoSuporte;
    private TextField txtHorasImpressao;
    private TextField txtTaxaFalha;
    private TextField txtValorKwh;
    private TextField txtHorasTrabalho;
    private TextField txtValorHora;
    private TextField txtManutencao;

    private RadioButton rbDiurna;
    private RadioButton rbNoturna;
    private CheckBox chkMargemLucro;

    private Label lblPrecoImpressora;
    private Label lblPotenciaImpressora;
    private TextArea txtDescricaoEscolha;

    private ImageView imgImpressora;
    private Label lblInfoModelo;
    private Label lblInfoDescricao;

    private Label lblErroResumo;
    private Label lblCustoMaterial;
    private Label lblCustoMaquina;
    private Label lblCustoEnergia;
    private Label lblCustoMaoObra;
    private Label lblCustoManutencao;
    private Label lblCustoTotal;
    private Label lblValorVenda;

    private Label lblIndicador;
    private Label lblResumoImpressora;
    private Label lblResumoMaterial;
    private Label lblResumoMaterialTotal;
    private Label lblResumoTempo;
    private Label lblResumoCustoPeca;

    private String ultimoResumo = "";
    private String ultimoCsv = "";
    private List<String> historico = new ArrayList<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        janela = primaryStage;

        criarComponentes();

        Label lblTitulo = new Label("Calculadora de Custos - Impressão 3D");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox colunas = new HBox(10, criarColunaEsquerda(), criarColunaDireita());
        colunas.setPadding(new Insets(6));
        colunas.setAlignment(Pos.TOP_CENTER);

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(6));
        layout.setTop(lblTitulo);
        BorderPane.setAlignment(lblTitulo, Pos.CENTER);
        layout.setCenter(colunas);
        layout.setBottom(criarBarraInferior());

        atualizarImpressora();
        limparResumo();

        Scene cena = new Scene(layout, 1180, 760);
        primaryStage.setTitle("Calculadora de Custos - Impressão 3D");
        primaryStage.setScene(cena);
        primaryStage.show();
    }

    private void criarComponentes() {
        comboImpressora = new ComboBox<>();
        comboImpressora.getItems().addAll(
                new Impressora3D("Ender 3", 1500.00, 350,
                        "Impressora popular, boa para projetos simples e de baixo custo.",
                        "img/ender3.jpg"),
                new Impressora3D("Creality K1", 3500.00, 500,
                        "Impressora mais rápida, indicada para produção com maior desempenho.",
                        "img/creality3d(1).jpg"),
                new Impressora3D("Bambu Lab A1", 4200.00, 400,
                        "Impressora moderna, equilibrada entre qualidade, velocidade e consumo.",
                        "img/bambu3d.jpg"));
        comboImpressora.getSelectionModel().selectFirst();
        comboImpressora.setOnAction(e -> atualizarImpressora());

        comboMaterial = new ComboBox<>();
        comboMaterial.getItems().addAll(
                new MaterialImpressao("PLA baixa densidade", 0.08),
                new MaterialImpressao("PLA média densidade", 0.12),
                new MaterialImpressao("PLA alta densidade", 0.18));
        comboMaterial.getSelectionModel().select(1);

        comboQualidade = new ComboBox<>();
        comboQualidade.getItems().addAll("Rascunho (0.8x)", "Normal (1.0x)", "Alta (1.2x)");
        comboQualidade.getSelectionModel().select(1);

        txtArquivo = new TextField("suporte-celular.stl");
        txtQuantidadeMaterial = new TextField("120");
        txtPesoSuporte = new TextField("0");
        txtHorasImpressao = new TextField("5");
        txtTaxaFalha = new TextField("10");
        txtValorKwh = new TextField("0.60");
        txtHorasTrabalho = new TextField("1");
        txtValorHora = new TextField("20");
        txtManutencao = new TextField("2.50");

        ToggleGroup grupoTarifa = new ToggleGroup();
        rbDiurna = new RadioButton("Diurna");
        rbNoturna = new RadioButton("Noturna");
        rbDiurna.setToggleGroup(grupoTarifa);
        rbNoturna.setToggleGroup(grupoTarifa);
        rbDiurna.setSelected(true);

        chkMargemLucro = new CheckBox("Aplicar Margem de Lucro (30%)");
        chkMargemLucro.setSelected(true);
    }

    private VBox criarColunaEsquerda() {
        VBox coluna = new VBox(8,
                criarSecaoEscolhaImpressora(),
                criarSecaoDadosProjeto(),
                criarSecaoParametrosAdicionais());
        coluna.setPrefWidth(460);
        return coluna;
    }

    private VBox criarColunaDireita() {
        VBox coluna = new VBox(8,
                criarSecaoInformacoesImpressora(),
                criarSecaoResumoCustos(),
                criarSecaoIndicadores(),
                criarSecaoResumoProjeto());
        coluna.setPrefWidth(480);
        return coluna;
    }

    private VBox criarSecaoEscolhaImpressora() {
        VBox painel = criarPainel("Escolha da Impressora");

        lblPrecoImpressora = new Label();
        lblPotenciaImpressora = new Label();
        HBox dadosImpressora = new HBox(20, lblPrecoImpressora, lblPotenciaImpressora);

        txtDescricaoEscolha = new TextArea();
        txtDescricaoEscolha.setEditable(false);
        txtDescricaoEscolha.setWrapText(true);
        txtDescricaoEscolha.setPrefRowCount(2);

        painel.getChildren().addAll(comboImpressora, dadosImpressora, txtDescricaoEscolha);
        return painel;
    }

    private VBox criarSecaoDadosProjeto() {
        VBox painel = criarPainel("Dados do Projeto");

        GridPane grid = criarGridFormulario();
        grid.add(new Label("Arquivo STL:"), 0, 0);
        // grid.add(componente, coluna, linha);
        grid.add(txtArquivo, 1, 0);

        grid.add(new Label("Material:"), 0, 1);
        grid.add(comboMaterial, 1, 1);

        grid.add(new Label("Quantidade de Material (g):"), 0, 2);
        grid.add(txtQuantidadeMaterial, 1, 2);

        grid.add(new Label("Peso de Suporte / Desperdício (g):"), 0, 3);
        grid.add(txtPesoSuporte, 1, 3);

        grid.add(new Label("Tempo de Impressão (h):"), 0, 4);
        grid.add(txtHorasImpressao, 1, 4);

        grid.add(new Label("Qualidade:"), 0, 5);
        grid.add(comboQualidade, 1, 5);

        painel.getChildren().add(grid);
        return painel;
    }

    private VBox criarSecaoParametrosAdicionais() {
        VBox painel = criarPainel("Parâmetros Adicionais");

        GridPane grid = criarGridFormulario();
        grid.add(new Label("Taxa de Falha (%):"), 0, 0);
        grid.add(txtTaxaFalha, 1, 0);

        grid.add(new Label("Tarifa de Energia (R$/kWh):"), 0, 1);
        grid.add(txtValorKwh, 1, 1);

        grid.add(new Label("Período:"), 0, 2);
        grid.add(new HBox(12, rbDiurna, rbNoturna), 1, 2);

        grid.add(new Label("Horas de Trabalho:"), 0, 3);
        grid.add(txtHorasTrabalho, 1, 3);

        grid.add(new Label("Valor da Mão de Obra (R$/h):"), 0, 4);
        grid.add(txtValorHora, 1, 4);

        grid.add(new Label("Manutenção (R$):"), 0, 5);
        grid.add(txtManutencao, 1, 5);

        Button btnCalcular = new Button("CALCULAR CUSTOS");
        btnCalcular.setMaxWidth(Double.MAX_VALUE);
        // Tipo CSS
        btnCalcular.setStyle("-fx-font-weight: bold; -fx-padding: 7px 20px;");
        // Evento de click, apenas receber ele e chamar o método de cálculo
        btnCalcular.setOnAction(e -> calcular());

        painel.getChildren().addAll(grid, chkMargemLucro, btnCalcular);
        return painel;
    }

    // Criar o método para criar aquela seção da direita(foto, nome/modelo, desc)
    /*
     * Criar um:
     * Um VBox principal (painel).
     * Dentro dele um HBox.
     * Dentro do HBox uma imagem e outro VBox.
     * Dentro desse VBox dois Labels.
     */
    private VBox criarSecaoInformacoesImpressora() {
        VBox painel = criarPainel("Informações da Impressora");

        imgImpressora = new ImageView();
        imgImpressora.setFitWidth(150);
        imgImpressora.setFitHeight(130);
        imgImpressora.setPreserveRatio(true); // manter a proporção

        lblInfoModelo = new Label();
        lblInfoModelo.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;"); // inserir alguns estilos

        lblInfoDescricao = new Label();
        lblInfoDescricao.setWrapText(true);
        lblInfoDescricao.setMaxWidth(300);

        VBox textos = new VBox(5, lblInfoModelo, lblInfoDescricao);
        HBox conteudo = new HBox(10, imgImpressora, textos);
        conteudo.setAlignment(Pos.CENTER_LEFT); // Centralizado verticalmente e Encostado à esquerda

        painel.getChildren().add(conteudo);
        return painel;
    }

    private VBox criarSecaoResumoCustos() {
        VBox painel = criarPainel("Resumo de Custos");

        lblErroResumo = new Label();
        lblErroResumo.setTextFill(Color.RED);
        lblErroResumo.setWrapText(true);

        lblCustoMaterial = new Label();
        lblCustoMaquina = new Label();
        lblCustoEnergia = new Label();
        lblCustoMaoObra = new Label();
        lblCustoManutencao = new Label();

        lblCustoTotal = new Label();
        lblCustoTotal.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        lblValorVenda = new Label();
        lblValorVenda.setStyle("-fx-font-weight: bold;");

        painel.getChildren().addAll(
                lblErroResumo,
                criarLinhaCusto(Color.GREEN, "Material:", lblCustoMaterial),
                criarLinhaCusto(Color.DODGERBLUE, "Máquina:", lblCustoMaquina),
                criarLinhaCusto(Color.GOLD, "Energia:", lblCustoEnergia),
                criarLinhaCusto(Color.RED, "Mão de Obra:", lblCustoMaoObra),
                criarLinhaCusto(Color.ORANGE, "Manutenção:", lblCustoManutencao),
                lblCustoTotal,
                lblValorVenda);
        return painel;
    }

    private VBox criarSecaoIndicadores() {
        VBox painel = criarPainel("Indicadores");
        lblIndicador = new Label("Calcule para ver o maior custo.");
        lblIndicador.setWrapText(true);
        painel.getChildren().add(lblIndicador);
        return painel;
    }

    private VBox criarSecaoResumoProjeto() {
        VBox painel = criarPainel("Resumo do Projeto");

        lblResumoImpressora = new Label();
        lblResumoMaterial = new Label();
        lblResumoMaterialTotal = new Label();
        lblResumoTempo = new Label();
        lblResumoCustoPeca = new Label();

        painel.getChildren().addAll(
                lblResumoImpressora,
                lblResumoMaterial,
                lblResumoMaterialTotal,
                lblResumoTempo,
                lblResumoCustoPeca);
        return painel;
    }

    private HBox criarBarraInferior() {
        Button btnComparar = new Button("COMPARAR IMPRESSORAS");
        Button btnSalvar = new Button("SALVAR ORÇAMENTO");
        Button btnHistorico = new Button("HISTÓRICO");
        Button btnExportar = new Button("EXPORTAR (CSV)");

        btnComparar.setOnAction(e -> compararImpressoras());
        btnSalvar.setOnAction(e -> salvarOrcamento());
        btnHistorico.setOnAction(e -> mostrarHistorico());
        btnExportar.setOnAction(e -> exportarCsv());

        HBox barra = new HBox(10, btnComparar, btnSalvar, btnHistorico, btnExportar);
        barra.setPadding(new Insets(6));
        barra.setAlignment(Pos.CENTER);
        return barra;
    }

    private VBox criarPainel(String titulo) {
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-weight: bold;");

        VBox painel = new VBox(5, lblTitulo);
        painel.setPadding(new Insets(7));
        painel.setStyle("-fx-border-color: #999999; -fx-border-radius: 6; -fx-background-radius: 6;");
        return painel;
    }

    private GridPane criarGridFormulario() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(5);
        return grid;
    }

    private HBox criarLinhaCusto(Color cor, String nome, Label lblValor) {
        Label bolinha = new Label("●");
        bolinha.setTextFill(cor);

        Label lblNome = new Label(nome);
        lblNome.setMinWidth(110);
        lblValor.setMinWidth(100);

        HBox linha = new HBox(8, bolinha, lblNome, lblValor);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }

    private void atualizarImpressora() {
        Impressora3D impressora = comboImpressora.getValue();

        lblPrecoImpressora.setText("Preço: " + formatarMoeda(impressora.getPreco()));
        lblPotenciaImpressora.setText("Potência: " + String.format("%.0f", impressora.getPotenciaWatts()) + " W");
        txtDescricaoEscolha.setText(impressora.getDescricao());

        lblInfoModelo.setText("Modelo: " + impressora.getModelo());
        lblInfoDescricao.setText("Descrição: " + impressora.getDescricao());

        carregarImagem(impressora);
    }

    private void carregarImagem(Impressora3D impressora) {
        File arquivo = new File(impressora.getCaminhoImagem());
        Image imagem = new Image(arquivo.toURI().toString(), 200, 180, true, true);
        imgImpressora.setImage(imagem);
    }

    private void calcular() {
        try {
            ResultadoCalculo resultado = calcularParaImpressora(comboImpressora.getValue());
            mostrarResultado(resultado);
            adicionarHistorico(resultado);
        } catch (NumberFormatException erro) {
            mostrarErroResumo(
                    "Erro: preencha os campos numéricos corretamente. Use ponto no lugar de vírgula. Exemplo: 2.50");
        }
    }

    private ResultadoCalculo calcularParaImpressora(Impressora3D impressora) {
        MaterialImpressao material = comboMaterial.getValue();

        double quantidade = lerNumero(txtQuantidadeMaterial);
        double pesoSuporte = lerNumero(txtPesoSuporte);
        double horasImpressao = lerNumero(txtHorasImpressao);
        double taxaFalha = lerNumero(txtTaxaFalha);
        double tarifaDiurna = lerNumero(txtValorKwh);
        double horasTrabalho = lerNumero(txtHorasTrabalho);
        double valorHora = lerNumero(txtValorHora);
        double manutencao = lerNumero(txtManutencao);
        double multiplicadorQualidade = obterMultiplicadorQualidade();

        double materialComPerda = (quantidade + pesoSuporte) * (1 + taxaFalha / 100);
        double custoMaterial = CalculadoraCusto.calcularMaterial(materialComPerda, material.getCustoPorGrama());
        double custoMaquina = CalculadoraCusto.calcularUsoMaquina(impressora.getPreco(), horasImpressao);

        double tarifaReal = rbNoturna.isSelected() ? tarifaDiurna * 0.80 : tarifaDiurna;
        double custoEnergia = CalculadoraCusto.calcularEnergia(impressora.getPotenciaWatts(), horasImpressao,
                tarifaReal)
                * multiplicadorQualidade;

        double custoMaoObra = CalculadoraCusto.calcularMaoDeObra(horasTrabalho, valorHora);
        double custoTotal = custoMaterial + custoMaquina + custoEnergia + custoMaoObra + manutencao;
        double valorVenda = chkMargemLucro.isSelected() ? custoTotal * 1.30 : custoTotal;

        return new ResultadoCalculo(
                txtArquivo.getText(),
                impressora,
                material,
                quantidade,
                pesoSuporte,
                materialComPerda,
                horasImpressao,
                horasTrabalho,
                taxaFalha,
                tarifaReal,
                multiplicadorQualidade,
                custoMaterial,
                custoMaquina,
                custoEnergia,
                custoMaoObra,
                manutencao,
                custoTotal,
                valorVenda);
    }

    private void mostrarResultado(ResultadoCalculo resultado) {
        lblErroResumo.setText("");

        lblCustoMaterial.setText(formatarMoeda(resultado.custoMaterial));
        lblCustoMaquina.setText(formatarMoeda(resultado.custoMaquina));
        lblCustoEnergia.setText(formatarMoeda(resultado.custoEnergia));
        lblCustoMaoObra.setText(formatarMoeda(resultado.custoMaoObra));
        lblCustoManutencao.setText(formatarMoeda(resultado.custoManutencao));

        lblCustoTotal.setText("CUSTO TOTAL: " + formatarMoeda(resultado.custoTotal));
        if (chkMargemLucro.isSelected()) {
            lblValorVenda.setText("VALOR DE VENDA SUGERIDO (30% LUCRO): " + formatarMoeda(resultado.valorVenda));
        } else {
            lblValorVenda.setText("VALOR SEM MARGEM: " + formatarMoeda(resultado.valorVenda));
        }

        lblIndicador.setText(criarIndicador(resultado));

        lblResumoImpressora.setText("[i] Impressora: " + resultado.impressora.getModelo());
        lblResumoMaterial.setText("[m] Material: " + resultado.material.getNome());
        lblResumoMaterialTotal
                .setText("[p] Material total (com perdas): " + formatarNumero(resultado.materialComPerda) + " g");
        lblResumoTempo.setText("[t] Tempo total: " + formatarNumero(resultado.horasImpressao) + " h");
        lblResumoCustoPeca.setText("[$] Custo por peça: " + formatarMoeda(resultado.valorVenda));

        ultimoResumo = montarResumoTexto(resultado);
        ultimoCsv = montarCsv(resultado);
    }

    private String criarIndicador(ResultadoCalculo r) {
        String nomeMaiorCusto = "Material";
        double maiorCusto = r.custoMaterial;

        if (r.custoMaquina > maiorCusto) {
            nomeMaiorCusto = "Máquina";
            maiorCusto = r.custoMaquina;
        }
        if (r.custoEnergia > maiorCusto) {
            nomeMaiorCusto = "Energia";
            maiorCusto = r.custoEnergia;
        }
        if (r.custoMaoObra > maiorCusto) {
            nomeMaiorCusto = "Mão de Obra";
            maiorCusto = r.custoMaoObra;
        }
        if (r.custoManutencao > maiorCusto) {
            nomeMaiorCusto = "Manutenção";
            maiorCusto = r.custoManutencao;
        }

        double percentual = r.custoTotal == 0 ? 0 : (maiorCusto / r.custoTotal) * 100;
        return nomeMaiorCusto + " representa " + String.format("%.0f", percentual) + "% do custo total";
    }

    private void mostrarErroResumo(String mensagem) {
        lblErroResumo.setText(mensagem);
        limparResumo();
    }

    private void limparResumo() {
        lblCustoMaterial.setText("R$ --,--");
        lblCustoMaquina.setText("R$ --,--");
        lblCustoEnergia.setText("R$ --,--");
        lblCustoMaoObra.setText("R$ --,--");
        lblCustoManutencao.setText("R$ --,--");
        lblCustoTotal.setText("CUSTO TOTAL: R$ --,--");
        lblValorVenda.setText("VALOR DE VENDA SUGERIDO (30% LUCRO): R$ --,--");
        lblIndicador.setText("Calcule para ver o maior custo.");
        lblResumoImpressora.setText("[i] Impressora: --");
        lblResumoMaterial.setText("[m] Material: --");
        lblResumoMaterialTotal.setText("[p] Material total (com perdas): -- g");
        lblResumoTempo.setText("[t] Tempo total: -- h");
        lblResumoCustoPeca.setText("[$] Custo por peça: R$ --,--");
    }

    private void compararImpressoras() {
        try {
            StringBuilder texto = new StringBuilder();

            for (Impressora3D impressora : comboImpressora.getItems()) {
                ResultadoCalculo resultado = calcularParaImpressora(impressora);
                texto.append(impressora.getModelo())
                        .append(": ")
                        .append(formatarMoeda(resultado.custoTotal))
                        .append("\n");
            }

            mostrarAlerta("Comparar Impressoras", texto.toString());
        } catch (NumberFormatException erro) {
            mostrarErroResumo("Erro: revise os campos numéricos antes de comparar.");
        }
    }

    private void salvarOrcamento() {
        try {
            ResultadoCalculo resultado = calcularParaImpressora(comboImpressora.getValue());
            ultimoResumo = montarResumoTexto(resultado);

            File arquivo = escolherArquivo("Salvar Orçamento", "orcamento.txt", "Arquivo de texto", "*.txt");
            if (arquivo != null) {
                escreverArquivo(arquivo, ultimoResumo);
                mostrarAlerta("Salvar Orçamento", "Orçamento salvo com sucesso.");
            }
        } catch (NumberFormatException erro) {
            mostrarErroResumo("Erro: revise os campos numéricos antes de salvar.");
        } catch (IOException erro) {
            mostrarAlerta("Erro ao Salvar", "Não foi possível salvar o arquivo.");
        }
    }

    private void mostrarHistorico() {
        if (historico.isEmpty()) {
            mostrarAlerta("Histórico", "Nenhum cálculo realizado ainda.");
            return;
        }

        StringBuilder texto = new StringBuilder();
        for (String item : historico) {
            texto.append(item).append("\n\n");
        }

        mostrarAlerta("Histórico", texto.toString());
    }

    private void exportarCsv() {
        try {
            ResultadoCalculo resultado = calcularParaImpressora(comboImpressora.getValue());
            ultimoCsv = montarCsv(resultado);

            File arquivo = escolherArquivo("Exportar CSV", "orcamento.csv", "Arquivo CSV", "*.csv");
            if (arquivo != null) {
                escreverArquivo(arquivo, ultimoCsv);
                mostrarAlerta("Exportar CSV", "CSV exportado com sucesso.");
            }
        } catch (NumberFormatException erro) {
            mostrarErroResumo("Erro: revise os campos numéricos antes de exportar.");
        } catch (IOException erro) {
            mostrarAlerta("Erro ao Exportar", "Não foi possível exportar o arquivo.");
        }
    }

    private void adicionarHistorico(ResultadoCalculo resultado) {
        String item = resultado.impressora.getModelo() + " | "
                + resultado.material.getNome() + " | Total: "
                + formatarMoeda(resultado.custoTotal) + " | Venda: "
                + formatarMoeda(resultado.valorVenda);

        historico.add(item);

        if (historico.size() > 5) {
            historico.remove(0);
        }
    }

    private File escolherArquivo(String titulo, String nomeSugerido, String descricao, String extensao) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(titulo);
        fileChooser.setInitialFileName(nomeSugerido);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(descricao, extensao));
        return fileChooser.showSaveDialog(janela);
    }

    private void escreverArquivo(File arquivo, String conteudo) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(arquivo))) {
            writer.print(conteudo);
        }
    }

    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alerta = new Alert(AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private String montarResumoTexto(ResultadoCalculo r) {
        return "Projeto: " + r.arquivo + "\n"
                + "Impressora: " + r.impressora.getModelo() + "\n"
                + "Material: " + r.material.getNome() + "\n"
                + "Material informado: " + formatarNumero(r.quantidadeMaterial) + " g\n"
                + "Suporte / desperdício: " + formatarNumero(r.pesoSuporte) + " g\n"
                + "Material total com perdas: " + formatarNumero(r.materialComPerda) + " g\n"
                + "Tempo de impressão: " + formatarNumero(r.horasImpressao) + " h\n"
                + "Horas de trabalho: " + formatarNumero(r.horasTrabalho) + " h\n"
                + "Taxa de falha: " + formatarNumero(r.taxaFalha) + "%\n"
                + "Tarifa real: " + formatarMoeda(r.tarifaReal) + " por kWh\n"
                + "Multiplicador de qualidade: " + formatarNumero(r.multiplicadorQualidade) + "x\n\n"
                + "Custo do material: " + formatarMoeda(r.custoMaterial) + "\n"
                + "Custo da máquina: " + formatarMoeda(r.custoMaquina) + "\n"
                + "Custo de energia: " + formatarMoeda(r.custoEnergia) + "\n"
                + "Custo de mão de obra: " + formatarMoeda(r.custoMaoObra) + "\n"
                + "Custo de manutenção: " + formatarMoeda(r.custoManutencao) + "\n\n"
                + "Custo total: " + formatarMoeda(r.custoTotal) + "\n"
                + "Valor final: " + formatarMoeda(r.valorVenda);
    }

    private String montarCsv(ResultadoCalculo r) {
        return "arquivo;impressora;material;material_total_g;tempo_h;custo_material;custo_maquina;custo_energia;custo_mao_obra;manutencao;custo_total;valor_final\n"
                + r.arquivo + ";"
                + r.impressora.getModelo() + ";"
                + r.material.getNome() + ";"
                + formatarNumero(r.materialComPerda) + ";"
                + formatarNumero(r.horasImpressao) + ";"
                + formatarNumero(r.custoMaterial) + ";"
                + formatarNumero(r.custoMaquina) + ";"
                + formatarNumero(r.custoEnergia) + ";"
                + formatarNumero(r.custoMaoObra) + ";"
                + formatarNumero(r.custoManutencao) + ";"
                + formatarNumero(r.custoTotal) + ";"
                + formatarNumero(r.valorVenda);
    }

    private double lerNumero(TextField campo) {
        return Double.parseDouble(campo.getText().trim());
    }

    private double obterMultiplicadorQualidade() {
        String qualidade = comboQualidade.getValue();

        if (qualidade.startsWith("Rascunho")) {
            return 0.8;
        }
        if (qualidade.startsWith("Alta")) {
            return 1.2;
        }
        return 1.0;
    }

    private String formatarMoeda(double valor) {
        return "R$ " + formatarNumero(valor);
    }

    private String formatarNumero(double valor) {
        return String.format("%.2f", valor).replace(".", ",");
    }

    private static class ResultadoCalculo {
        String arquivo;
        Impressora3D impressora;
        MaterialImpressao material;
        double quantidadeMaterial;
        double pesoSuporte;
        double materialComPerda;
        double horasImpressao;
        double horasTrabalho;
        double taxaFalha;
        double tarifaReal;
        double multiplicadorQualidade;
        double custoMaterial;
        double custoMaquina;
        double custoEnergia;
        double custoMaoObra;
        double custoManutencao;
        double custoTotal;
        double valorVenda;

        ResultadoCalculo(String arquivo, Impressora3D impressora, MaterialImpressao material,
                double quantidadeMaterial, double pesoSuporte, double materialComPerda,
                double horasImpressao, double horasTrabalho, double taxaFalha, double tarifaReal,
                double multiplicadorQualidade, double custoMaterial, double custoMaquina,
                double custoEnergia, double custoMaoObra, double custoManutencao,
                double custoTotal, double valorVenda) {
            this.arquivo = arquivo;
            this.impressora = impressora;
            this.material = material;
            this.quantidadeMaterial = quantidadeMaterial;
            this.pesoSuporte = pesoSuporte;
            this.materialComPerda = materialComPerda;
            this.horasImpressao = horasImpressao;
            this.horasTrabalho = horasTrabalho;
            this.taxaFalha = taxaFalha;
            this.tarifaReal = tarifaReal;
            this.multiplicadorQualidade = multiplicadorQualidade;
            this.custoMaterial = custoMaterial;
            this.custoMaquina = custoMaquina;
            this.custoEnergia = custoEnergia;
            this.custoMaoObra = custoMaoObra;
            this.custoManutencao = custoManutencao;
            this.custoTotal = custoTotal;
            this.valorVenda = valorVenda;
        }
    }
}

class Impressora3D {
    private String modelo;
    private double preco;
    private double potenciaWatts;
    private String descricao;
    private String caminhoImagem;

    public Impressora3D(String modelo, double preco, double potenciaWatts, String descricao, String caminhoImagem) {
        this.modelo = modelo;
        this.preco = preco;
        this.potenciaWatts = potenciaWatts;
        this.descricao = descricao;
        this.caminhoImagem = caminhoImagem;
    }

    public String getModelo() {
        return modelo;
    }

    public double getPreco() {
        return preco;
    }

    public double getPotenciaWatts() {
        return potenciaWatts;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCaminhoImagem() {
        return caminhoImagem;
    }

    @Override
    public String toString() {
        return modelo;
    }
}

class MaterialImpressao {
    private String nome;
    private double custoPorGrama;

    public MaterialImpressao(String nome, double custoPorGrama) {
        this.nome = nome;
        this.custoPorGrama = custoPorGrama;
    }

    public String getNome() {
        return nome;
    }

    public double getCustoPorGrama() {
        return custoPorGrama;
    }

    @Override
    public String toString() {
        return nome;
    }
}

class CalculadoraCusto {

    public static double calcularMaterial(double gramas, double custoPorGrama) {
        return gramas * custoPorGrama;
    }

    public static double calcularEnergia(double potenciaWatts, double horas, double valorKwh) {
        double energiaKwh = (potenciaWatts / 1000) * horas;
        return energiaKwh * valorKwh;
    }

    public static double calcularMaoDeObra(double horasTrabalho, double valorHora) {
        return horasTrabalho * valorHora;
    }

    public static double calcularUsoMaquina(double precoImpressora, double horasImpressao) {
        double horasTotais = 2 * 365 * 8;
        double custoPorHora = precoImpressora / horasTotais;
        return custoPorHora * horasImpressao;
    }
}
