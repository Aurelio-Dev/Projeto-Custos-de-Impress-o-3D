import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class App extends Application {

    private ComboBox<Impressora3D> comboImpressora;
    private ComboBox<MaterialImpressao> comboMaterial;

    private TextField txtArquivo;
    private TextField txtQuantidadeMaterial;
    private TextField txtHorasImpressao;
    private TextField txtValorKwh;
    private TextField txtHorasTrabalho;
    private TextField txtValorHora;
    private TextField txtManutencao;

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

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        criarComponentes();

        Label lblTitulo = new Label("Calculadora de Custos - Impressao 3D");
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
        primaryStage.setTitle("Calculadora de Custos - Impressao 3D");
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
                        "Impressora mais rapida, indicada para producao com maior desempenho.",
                        "img/creality3d(1).jpg"),
                new Impressora3D("Bambu Lab A1", 4200.00, 400,
                        "Impressora moderna, equilibrada entre qualidade, velocidade e consumo.",
                        "img/bambu3d.jpg"));
        comboImpressora.getSelectionModel().selectFirst();
        comboImpressora.setOnAction(e -> atualizarImpressora());

        comboMaterial = new ComboBox<>();
        comboMaterial.getItems().addAll(
                new MaterialImpressao("PLA baixa densidade", 0.08),
                new MaterialImpressao("PLA media densidade", 0.12),
                new MaterialImpressao("PLA alta densidade", 0.18));
        comboMaterial.getSelectionModel().select(1);

        txtArquivo = new TextField("suporte-celular.stl");
        txtQuantidadeMaterial = new TextField("120");
        txtHorasImpressao = new TextField("5");
        txtValorKwh = new TextField("0.60");
        txtHorasTrabalho = new TextField("1");
        txtValorHora = new TextField("20");
        txtManutencao = new TextField("2.50");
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
                criarSecaoResumoCustos());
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
        // grid.add(componente, coluna, linha);
        grid.add(new Label("Arquivo STL:"), 0, 0);
        grid.add(txtArquivo, 1, 0);

        grid.add(new Label("Material:"), 0, 1);
        grid.add(comboMaterial, 1, 1);

        grid.add(new Label("Quantidade de Material (g):"), 0, 2);
        grid.add(txtQuantidadeMaterial, 1, 2);

        grid.add(new Label("Tempo de Impressao (h):"), 0, 3);
        grid.add(txtHorasImpressao, 1, 3);

        painel.getChildren().add(grid);
        return painel;
    }

    private VBox criarSecaoParametrosAdicionais() {
        VBox painel = criarPainel("Parametros Adicionais");

        GridPane grid = criarGridFormulario();
        grid.add(new Label("Tarifa de Energia (R$/kWh):"), 0, 0);
        grid.add(txtValorKwh, 1, 0);

        grid.add(new Label("Horas de Trabalho:"), 0, 1);
        grid.add(txtHorasTrabalho, 1, 1);

        grid.add(new Label("Valor da Mao de Obra (R$/h):"), 0, 2);
        grid.add(txtValorHora, 1, 2);

        grid.add(new Label("Manutencao (R$):"), 0, 3);
        grid.add(txtManutencao, 1, 3);

        Button btnCalcular = new Button("CALCULAR CUSTOS");
        btnCalcular.setMaxWidth(Double.MAX_VALUE);
        btnCalcular.setStyle("-fx-font-weight: bold; -fx-padding: 7px 20px;");
        // Evento de click, apenas receber ele e chamar o método de cálculo
        btnCalcular.setOnAction(e -> calcular());

        painel.getChildren().addAll(grid, btnCalcular);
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
        VBox painel = criarPainel("Informacoes da Impressora");

        imgImpressora = new ImageView();
        imgImpressora.setFitWidth(150);
        imgImpressora.setFitHeight(130);
        imgImpressora.setPreserveRatio(true); // manter a proporção

        lblInfoModelo = new Label();
        lblInfoModelo.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        lblInfoDescricao = new Label();
        lblInfoDescricao.setWrapText(true);
        lblInfoDescricao.setMaxWidth(300);

        VBox textos = new VBox(5, lblInfoModelo, lblInfoDescricao);
        HBox conteudo = new HBox(10, imgImpressora, textos);
        conteudo.setAlignment(Pos.CENTER_LEFT);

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
                criarLinhaCusto(Color.DODGERBLUE, "Maquina:", lblCustoMaquina),
                criarLinhaCusto(Color.GOLD, "Energia:", lblCustoEnergia),
                criarLinhaCusto(Color.RED, "Mao de Obra:", lblCustoMaoObra),
                criarLinhaCusto(Color.ORANGE, "Manutencao:", lblCustoManutencao),
                lblCustoTotal,
                lblValorVenda);
        return painel;
    }

    private HBox criarBarraInferior() {
        Button btnComparar = new Button("COMPARAR IMPRESSORAS");
        btnComparar.setOnAction(e -> compararImpressoras());

        HBox barra = new HBox(10, btnComparar);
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
        Label bolinha = new Label("*");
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

        lblPrecoImpressora.setText("Preco: " + formatarMoeda(impressora.getPreco()));
        lblPotenciaImpressora.setText("Potencia: " + String.format("%.0f", impressora.getPotenciaWatts()) + " W");
        txtDescricaoEscolha.setText(impressora.getDescricao());

        lblInfoModelo.setText("Modelo: " + impressora.getModelo());
        lblInfoDescricao.setText("Descricao: " + impressora.getDescricao());

        carregarImagem(impressora);
    }

    private void carregarImagem(Impressora3D impressora) {
        String caminho = java.nio.file.Paths.get(impressora.getCaminhoImagem()).toUri().toString();
        Image imagem = new Image(caminho, 200, 180, true, true);
        imgImpressora.setImage(imagem);
    }

    private void calcular() {
        try {
            ResultadoCalculo resultado = calcularParaImpressora(comboImpressora.getValue());
            mostrarResultado(resultado);
        } catch (NumberFormatException erro) {
            mostrarErroResumo("Erro: preencha os campos numericos corretamente. Use ponto no lugar de virgula. Exemplo: 2.50");
        }
    }

    private ResultadoCalculo calcularParaImpressora(Impressora3D impressora) {
        MaterialImpressao material = comboMaterial.getValue();

        double quantidade = lerNumero(txtQuantidadeMaterial);
        double horasImpressao = lerNumero(txtHorasImpressao);
        double valorKwh = lerNumero(txtValorKwh);
        double horasTrabalho = lerNumero(txtHorasTrabalho);
        double valorHora = lerNumero(txtValorHora);
        double manutencao = lerNumero(txtManutencao);

        double materialComPerda = quantidade * 1.10;
        double custoMaterial = CalculadoraCusto.calcularMaterial(materialComPerda, material.getCustoPorGrama());
        double custoMaquina = CalculadoraCusto.calcularUsoMaquina(impressora.getPreco(), horasImpressao);
        double custoEnergia = CalculadoraCusto.calcularEnergia(impressora.getPotenciaWatts(), horasImpressao, valorKwh);
        double custoMaoObra = CalculadoraCusto.calcularMaoDeObra(horasTrabalho, valorHora);
        double custoTotal = custoMaterial + custoMaquina + custoEnergia + custoMaoObra + manutencao;
        double valorVenda = custoTotal * 1.30;

        return new ResultadoCalculo(
                txtArquivo.getText(),
                impressora,
                material,
                quantidade,
                materialComPerda,
                horasImpressao,
                horasTrabalho,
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
        lblValorVenda.setText("VALOR DE VENDA SUGERIDO (30% LUCRO): " + formatarMoeda(resultado.valorVenda));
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
            mostrarErroResumo("Erro: revise os campos numericos antes de comparar.");
        }
    }

    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alerta = new Alert(AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private double lerNumero(TextField campo) {
        return Double.parseDouble(campo.getText().trim());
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
        double materialComPerda;
        double horasImpressao;
        double horasTrabalho;
        double custoMaterial;
        double custoMaquina;
        double custoEnergia;
        double custoMaoObra;
        double custoManutencao;
        double custoTotal;
        double valorVenda;

        ResultadoCalculo(String arquivo, Impressora3D impressora, MaterialImpressao material,
                double quantidadeMaterial, double materialComPerda,
                double horasImpressao, double horasTrabalho,
                double custoMaterial, double custoMaquina, double custoEnergia,
                double custoMaoObra, double custoManutencao, double custoTotal,
                double valorVenda) {
            this.arquivo = arquivo;
            this.impressora = impressora;
            this.material = material;
            this.quantidadeMaterial = quantidadeMaterial;
            this.materialComPerda = materialComPerda;
            this.horasImpressao = horasImpressao;
            this.horasTrabalho = horasTrabalho;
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
