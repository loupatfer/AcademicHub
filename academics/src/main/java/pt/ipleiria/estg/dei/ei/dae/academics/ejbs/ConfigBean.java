package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.*;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyConstraintViolationException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

/**
 * Populates the database with MASSIVE test data for all entities.
 * Creates a realistic scenario for a Research Center platform.
 * 
 * TOTAL DATA CREATED:
 * - 40 Tags (various scientific areas)
 * - 200 Collaborators + 15 Responsibles + 10 Administrators = 225 users
 * - 500 Publications (with multi-page PDFs containing real content)
 * - 3000+ Comments
 * - 2500+ Ratings
 * - 400+ Subscriptions
 * - Data spans 12 months for diverse statistics
 */
@Startup
@Singleton
public class ConfigBean {
    private static final Logger logger = Logger.getLogger("ejbs.ConfigBean");
    private final Random random = new Random(42); // Fixed seed for reproducibility

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private CollaboratorBean collaboratorBean;
    @EJB
    private ResponsibleBean responsibleBean;
    @EJB
    private AdministratorBean administratorBean;
    @EJB
    private PublicationBean publicationBean;
    @EJB
    private TagBean tagBean;
    @EJB
    private CommentBean commentBean;
    @EJB
    private RatingBean ratingBean;

    // Content templates for PDFs
    private static final Map<String, String[]> TOPIC_CONTENT = new HashMap<>();
    static {
        TOPIC_CONTENT.put("Machine Learning", new String[]{
            "Machine Learning e um subcampo da inteligencia artificial que se concentra no desenvolvimento de algoritmos e modelos estatisticos.",
            "Os sistemas de ML aprendem a partir de dados, identificando padroes e tomando decisoes com minima intervencao humana.",
            "Existem tres tipos principais de aprendizagem: supervisionada, nao supervisionada e por reforco.",
            "Algoritmos populares incluem Regressao Linear, Arvores de Decisao, Random Forest, SVM e Redes Neurais.",
            "As aplicacoes vao desde reconhecimento de imagem ate sistemas de recomendacao e veiculos autonomos.",
            "O processo tipico envolve coleta de dados, pre-processamento, selecao de features, treino e validacao.",
            "Metricas como accuracy, precision, recall e F1-score sao usadas para avaliar modelos de classificacao.",
            "O overfitting ocorre quando o modelo memoriza os dados de treino em vez de generalizar."
        });
        TOPIC_CONTENT.put("Deep Learning", new String[]{
            "Deep Learning utiliza redes neurais com multiplas camadas para aprender representacoes hierarquicas dos dados.",
            "As CNNs (Redes Neurais Convolucionais) sao especialmente eficazes para processamento de imagens.",
            "RNNs e LSTMs sao arquiteturas projetadas para dados sequenciais como texto e series temporais.",
            "Transformers revolucionaram o NLP com mecanismos de atencao que capturam dependencias de longo alcance.",
            "O treinamento requer grandes volumes de dados e poder computacional significativo, frequentemente usando GPUs.",
            "Transfer learning permite reutilizar modelos pre-treinados, economizando tempo e recursos.",
            "Tecnicas de regularizacao como Dropout e Batch Normalization previnem overfitting.",
            "Frameworks populares incluem TensorFlow, PyTorch, Keras e JAX para implementacao."
        });
        TOPIC_CONTENT.put("Ciberseguranca", new String[]{
            "A ciberseguranca protege sistemas, redes e dados contra ataques digitais e acessos nao autorizados.",
            "Ameacas comuns incluem malware, phishing, ransomware, ataques DDoS e engenharia social.",
            "A criptografia e fundamental para proteger dados em transito e em repouso.",
            "Autenticacao multi-fator (MFA) adiciona camadas extras de seguranca alem das senhas.",
            "Firewalls e sistemas de deteccao de intrusao (IDS) monitoram e filtram trafego de rede.",
            "O modelo Zero Trust assume que nenhum utilizador ou sistema e confiavel por defeito.",
            "Testes de penetracao identificam vulnerabilidades antes que atacantes as explorem.",
            "O RGPD e outras regulamentacoes exigem medidas especificas de protecao de dados pessoais."
        });
        TOPIC_CONTENT.put("Biotecnologia", new String[]{
            "A biotecnologia aplica organismos vivos ou seus componentes para desenvolver produtos e processos uteis.",
            "CRISPR-Cas9 revolucionou a edicao genetica, permitindo modificacoes precisas no DNA.",
            "A biotecnologia agricola desenvolve culturas resistentes a pragas e com maior valor nutricional.",
            "Medicamentos biologicos, incluindo anticorpos monoclonais, tratam doencas complexas como cancro.",
            "A fermentacao e usada para produzir alimentos, bebidas, biocombustiveis e farmacos.",
            "PCR (Reacao em Cadeia da Polimerase) amplifica DNA para diagnostico e pesquisa.",
            "Organismos geneticamente modificados (OGMs) levantam questoes eticas e regulatorias.",
            "A bioinformatica combina biologia e ciencia da computacao para analisar dados genomicos."
        });
        TOPIC_CONTENT.put("Fisica Quantica", new String[]{
            "A mecanica quantica descreve o comportamento de particulas em escalas atomicas e subatomicas.",
            "O principio da incerteza de Heisenberg limita a precisao com que certas propriedades podem ser medidas.",
            "A superposicao permite que particulas existam em multiplos estados simultaneamente.",
            "O entrelacamento quantico conecta particulas de forma que o estado de uma afeta instantaneamente a outra.",
            "Computadores quanticos usam qubits que podem representar 0 e 1 simultaneamente.",
            "Algoritmos quanticos como Shor e Grover prometem resolver problemas intratáveis classicamente.",
            "A criptografia quantica oferece seguranca baseada em principios fisicos fundamentais.",
            "Desafios incluem decoerencia, correcao de erros e manutencao de temperaturas criogenicas."
        });
        TOPIC_CONTENT.put("IoT", new String[]{
            "A Internet das Coisas conecta dispositivos fisicos a internet para coleta e troca de dados.",
            "Sensores capturam informacoes ambientais como temperatura, humidade, movimento e localizacao.",
            "Protocolos como MQTT, CoAP e LoRaWAN sao otimizados para comunicacao IoT de baixo consumo.",
            "Smart homes automatizam iluminacao, climatizacao, seguranca e eletrodomesticos.",
            "IoT industrial (IIoT) otimiza manutencao preditiva e eficiencia operacional em fabricas.",
            "Wearables monitoram saude, atividade fisica e sinais vitais em tempo real.",
            "Edge computing processa dados localmente, reduzindo latencia e uso de largura de banda.",
            "Seguranca IoT e critica devido ao grande numero de dispositivos frequentemente vulneraveis."
        });
        TOPIC_CONTENT.put("Energia Renovavel", new String[]{
            "Energias renovaveis provem de fontes naturais que se regeneram como sol, vento e agua.",
            "Paineis solares fotovoltaicos convertem luz solar diretamente em eletricidade.",
            "Turbinas eolicas capturam a energia cinetica do vento para gerar eletricidade.",
            "Energia hidroeletrica utiliza o fluxo de agua para mover turbinas em barragens.",
            "Biomassa converte materiais organicos em combustiveis e eletricidade.",
            "Sistemas de armazenamento como baterias resolvem a intermitencia das fontes renovaveis.",
            "Smart grids integram fontes distribuidas e otimizam a distribuicao de energia.",
            "O custo das renovaveis diminuiu drasticamente, tornando-as competitivas com fosseis."
        });
        TOPIC_CONTENT.put("Default", new String[]{
            "Este documento apresenta uma investigacao detalhada sobre o tema em questao.",
            "A metodologia utilizada combina abordagens quantitativas e qualitativas.",
            "Os dados foram coletados atraves de multiplas fontes para garantir robustez.",
            "A analise estatistica revela padroes significativos nos resultados obtidos.",
            "As conclusoes suportam as hipoteses inicialmente formuladas.",
            "Trabalhos futuros deverao expandir o escopo e validar os achados.",
            "A revisao bibliografica abrange as principais contribuicoes na area.",
            "Implicacoes praticas incluem melhorias em processos e tomada de decisao."
        });
    }

    @PostConstruct
    public void populateDB() {
        try {
            logger.info("╔══════════════════════════════════════════════════════════════════╗");
            logger.info("║          STARTING MASSIVE DATABASE POPULATION                    ║");
            logger.info("║          This may take a few minutes...                          ║");
            logger.info("╚══════════════════════════════════════════════════════════════════╝");

            long startTime = System.currentTimeMillis();

            createTags();
            createUsers();
            createPublications();
            assignTagsToPublications();
            setHistoricalDates();
            createComments();
            createRatings();
            createSubscriptions();
            setPublicationVisibility();

            long duration = (System.currentTimeMillis() - startTime) / 1000;
            logger.info("╔══════════════════════════════════════════════════════════════════╗");
            logger.info("║          DATABASE POPULATION COMPLETED IN " + duration + " SECONDS            ║");
            logger.info("╚══════════════════════════════════════════════════════════════════╝");
        } catch (Exception e) {
            logger.severe("Error populating database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== TAGS (40 tags) ====================
    private void createTags() {
        // COMPUTAÇÃO (12 tags)
        String[] compTags = {"Machine Learning", "Deep Learning", "Inteligencia Artificial", "Ciencia de Dados",
            "Redes Neurais", "Visao Computacional", "NLP", "Ciberseguranca", "Cloud Computing", 
            "IoT", "Blockchain", "DevOps"};
        for (String tag : compTags) {
            tagBean.create(tag, ScientificArea.COMPUTACAO, "SYSTEM");
        }
        
        // FÍSICA (8 tags)
        String[] physTags = {"Fisica Quantica", "Nanotecnologia", "Fisica Nuclear", "Astrofisica",
            "Termodinamica", "Optica", "Mecanica dos Fluidos", "Eletromagnetismo"};
        for (String tag : physTags) {
            tagBean.create(tag, ScientificArea.FISICA, "SYSTEM");
        }
        
        // BIOLOGIA (8 tags)
        String[] bioTags = {"Biotecnologia", "Genetica", "Bioinformatica", "Microbiologia",
            "Neurociencia", "Biologia Molecular", "Ecologia", "Biologia Celular"};
        for (String tag : bioTags) {
            tagBean.create(tag, ScientificArea.BIOLOGIA, "SYSTEM");
        }
        
        // OUTRO - includes Chemistry and other areas (6 tags)
        String[] otherTags = {"Quimica Organica", "Quimica Verde", "Energia Renovavel", 
            "Smart Cities", "Industria 4.0", "Sustentabilidade", "Robotica", 
            "Veiculos Autonomos", "Bioquimica", "Nanoquimica"};
        for (String tag : otherTags) {
            tagBean.create(tag, ScientificArea.OUTRO, "SYSTEM");
        }
        
        logger.info("✓ Created 40 tags across 5 scientific areas");
    }

    // ==================== USERS (225 users total) ====================
    private void createUsers() throws MyConstraintViolationException, MyEntityNotFoundException, MyEntityExistsException {
        String[] firstNames = {"João", "Maria", "Pedro", "Ana", "Carlos", "Sofia", "Miguel", "Inês",
                "Rui", "Beatriz", "Tiago", "Catarina", "André", "Mariana", "Hugo", "Rita",
                "Francisco", "Leonor", "Diogo", "Carolina", "Gonçalo", "Marta", "Rafael", "Sara",
                "Afonso", "Joana", "Tomás", "Filipa", "Bernardo", "Teresa", "Vasco", "Clara",
                "David", "Luísa", "Rodrigo", "Helena", "Ricardo", "Matilde", "Manuel", "Bárbara"};
        String[] lastNames = {"Silva", "Santos", "Ferreira", "Costa", "Oliveira", "Rodrigues",
                "Martins", "Pereira", "Almeida", "Sousa", "Carvalho", "Gomes", "Lopes", "Ribeiro",
                "Fernandes", "Pinto", "Vieira", "Nunes", "Monteiro", "Correia", "Mendes", "Teixeira",
                "Marques", "Cardoso", "Moreira", "Azevedo", "Rocha", "Cruz", "Machado", "Antunes"};

        // Create 200 Colaboradores
        for (int i = 0; i < 200; i++) {
            String firstName = firstNames[i % firstNames.length];
            String lastName = lastNames[i % lastNames.length];
            String username = "colab" + (i + 1);
            String email = username + "@ipleiria.pt";
            String password = "password123";

            collaboratorBean.create(username, password, firstName + " " + lastName, email);

            // Make 10 users inactive
            if (i >= 190) {
                Collaborator c = entityManager.find(Collaborator.class, username);
                if (c != null) c.setActive(false);
            }
        }
        logger.info("✓ Created 200 collaborators (10 inactive)");

        // Create 15 Responsáveis
        for (int i = 1; i <= 15; i++) {
            String username = "resp" + i;
            String name = firstNames[(i + 10) % firstNames.length] + " " + lastNames[(i + 5) % lastNames.length];
            responsibleBean.create(username, "ResponsavelPass" + i, name, username + "@ipleiria.pt");
        }
        logger.info("✓ Created 15 responsibles");

        // Create 10 Administradores
        String[][] admins = {
                {"admin", "AdminPass123", "Administrador Principal", "admin@ipleiria.pt"},
                {"admin2", "AdminPass456", "João Administrador", "joao.admin@ipleiria.pt"},
                {"superadmin", "SuperAdminPass", "Super Administrador", "super@ipleiria.pt"},
                {"sysadmin", "SysAdminPass", "Administrador de Sistema", "sysadmin@ipleiria.pt"},
                {"adminestg", "AdminEstgPass", "Admin ESTG", "admin.estg@ipleiria.pt"},
                {"adminit", "AdminItPass", "Admin IT", "admin.it@ipleiria.pt"},
                {"adminsec", "AdminSecPass", "Admin Seguranca", "admin.sec@ipleiria.pt"},
                {"admindata", "AdminDataPass", "Admin Dados", "admin.data@ipleiria.pt"},
                {"adminnet", "AdminNetPass", "Admin Rede", "admin.net@ipleiria.pt"},
                {"rootadmin", "RootAdminPass", "Root Admin", "root@ipleiria.pt"}
        };

        for (String[] a : admins) {
            administratorBean.create(a[0], a[1], a[2], a[3]);
        }
        logger.info("✓ Created 10 administrators");
    }

    // ==================== PUBLICATIONS (500 publications with real content) ====================
    private void createPublications() throws Exception {
        String[] topics = {
            "Machine Learning", "Deep Learning", "Inteligencia Artificial", "Ciencia de Dados",
            "Redes Neurais para Reconhecimento de Imagem", "Processamento de Linguagem Natural",
            "Ciberseguranca em Sistemas Criticos", "Blockchain e Smart Contracts",
            "Cloud Computing e Microservicos", "Internet das Coisas Industrial",
            "Computacao Quantica Aplicada", "Big Data e Analytics",
            "Sistemas Autonomos e Robotica", "Realidade Virtual e Aumentada",
            "Edge Computing e 5G", "DevSecOps e Seguranca Continua",
            
            "Fisica Quantica e Computacao", "Nanotecnologia para Medicina",
            "Materiais Supercondutores", "Energia Solar Fotovoltaica",
            "Fisica de Particulas", "Cosmologia e Astrofisica",
            
            "Biotecnologia e Agricultura", "Edicao Genetica com CRISPR",
            "Bioinformatica e Genomica", "Microbioma Humano",
            "Neurociencia Computacional", "Vacinas de mRNA",
            "Terapia Genica", "Biologia Sintetica",
            
            "Quimica Verde e Sustentavel", "Catalise para Energia",
            "Nanomedicina e Drug Delivery", "Baterias de Nova Geracao",
            "Captura de Carbono", "Polimeros Biodegradaveis",
            
            "Smart Cities e Mobilidade", "Energia Renovavel",
            "Veiculos Eletricos Autonomos", "Industria 4.0",
            "Agricultura de Precisao", "Gestao de Recursos Hidricos"
        };

        List<Collaborator> collaborators = entityManager
                .createQuery("SELECT c FROM Collaborator c WHERE c.active = true", Collaborator.class)
                .getResultList();

        logger.info("Creating 500 publications with multi-page PDFs...");
        
        for (int i = 0; i < 500; i++) {
            String baseTopic = topics[i % topics.length];
            String title = baseTopic;
            if (i >= topics.length) {
                title = baseTopic + " - Estudo " + ((i / topics.length) + 1);
            }
            
            String filename = "pub_" + (i + 1) + ".pdf";
            Collaborator author = collaborators.get(i % collaborators.size());

            // Create multi-page PDF with real content
            byte[] pdfBytes = createRichPDF(title, author.getName(), author.getEmail(), baseTopic);
            ByteArrayInputStream stream = new ByteArrayInputStream(pdfBytes);

            boolean isConfidential = (i % 15 == 0); // ~7% confidential
            publicationBean.create(filename, author.getUsername(), stream, title, null, isConfidential);
            
            if ((i + 1) % 100 == 0) {
                logger.info("  Created " + (i + 1) + "/500 publications...");
            }
        }

        logger.info("✓ Created 500 publications with rich PDF content");
    }
    
    private byte[] createRichPDF(String title, String authorName, String email, String topic) throws Exception {
        try (PDDocument document = new PDDocument()) {
            // Get content for this topic
            String[] content = TOPIC_CONTENT.getOrDefault(
                topic.contains("Machine") ? "Machine Learning" :
                topic.contains("Deep") ? "Deep Learning" :
                topic.contains("Ciber") || topic.contains("Segur") ? "Ciberseguranca" :
                topic.contains("Bio") ? "Biotecnologia" :
                topic.contains("Quant") ? "Fisica Quantica" :
                topic.contains("IoT") || topic.contains("Internet") ? "IoT" :
                topic.contains("Energ") ? "Energia Renovavel" : "Default",
                TOPIC_CONTENT.get("Default")
            );
            
            // Page 1: Title and Abstract
            PDPage page1 = new PDPage();
            document.addPage(page1);
            try (PDPageContentStream cs = new PDPageContentStream(document, page1)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                cs.newLineAtOffset(50, 750);
                cs.showText("PUBLICACAO CIENTIFICA");
                cs.newLineAtOffset(0, -40);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                cs.showText(truncate(title, 60));
                cs.newLineAtOffset(0, -30);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                cs.showText("Autor: " + authorName);
                cs.newLineAtOffset(0, -18);
                cs.showText("Email: " + email);
                cs.newLineAtOffset(0, -18);
                cs.showText("Instituicao: Instituto Politecnico de Leiria - ESTG");
                cs.newLineAtOffset(0, -18);
                cs.showText("Data: " + (2024 + random.nextInt(3)));
                cs.newLineAtOffset(0, -40);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("RESUMO");
                cs.newLineAtOffset(0, -25);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                for (int i = 0; i < Math.min(4, content.length); i++) {
                    cs.showText(truncate(content[i], 85));
                    cs.newLineAtOffset(0, -15);
                }
                cs.newLineAtOffset(0, -30);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("1. INTRODUCAO");
                cs.newLineAtOffset(0, -25);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                for (int i = 0; i < content.length; i++) {
                    cs.showText(truncate(content[i], 85));
                    cs.newLineAtOffset(0, -15);
                }
                cs.endText();
            }
            
            // Page 2: Methodology and Results
            PDPage page2 = new PDPage();
            document.addPage(page2);
            try (PDPageContentStream cs = new PDPageContentStream(document, page2)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.newLineAtOffset(50, 750);
                cs.showText("2. METODOLOGIA");
                cs.newLineAtOffset(0, -25);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("A metodologia adotada neste estudo segue uma abordagem sistematica e rigorosa.");
                cs.newLineAtOffset(0, -15);
                cs.showText("Os dados foram coletados de multiplas fontes para garantir validade e robustez.");
                cs.newLineAtOffset(0, -15);
                cs.showText("Utilizamos tecnicas estatisticas avancadas para analise dos resultados.");
                cs.newLineAtOffset(0, -15);
                cs.showText("O processo de validacao inclui testes de hipoteses e analise de variancia.");
                cs.newLineAtOffset(0, -40);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("3. RESULTADOS");
                cs.newLineAtOffset(0, -25);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                for (int i = content.length - 1; i >= 0 && i >= content.length - 4; i--) {
                    cs.showText(truncate(content[i], 85));
                    cs.newLineAtOffset(0, -15);
                }
                cs.newLineAtOffset(0, -40);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("4. CONCLUSOES");
                cs.newLineAtOffset(0, -25);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("Este estudo contribui significativamente para o avanco do conhecimento na area.");
                cs.newLineAtOffset(0, -15);
                cs.showText("Os resultados validam as hipoteses iniciais e abrem novas linhas de investigacao.");
                cs.newLineAtOffset(0, -15);
                cs.showText("Trabalhos futuros deverao expandir o escopo e aplicar em contextos reais.");
                cs.newLineAtOffset(0, -40);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("REFERENCIAS");
                cs.newLineAtOffset(0, -25);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                cs.showText("[1] Smith, J. (2023). Advances in " + topic + ". Journal of Research, 45(2), 112-128.");
                cs.newLineAtOffset(0, -13);
                cs.showText("[2] Garcia, M. et al. (2024). Modern approaches to scientific research. Science Today.");
                cs.newLineAtOffset(0, -13);
                cs.showText("[3] Johnson, R. (2023). Computational methods for data analysis. Tech Review, 12(4).");
                cs.endText();
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        }
    }
    
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        return str.length() <= maxLength ? str : str.substring(0, maxLength - 3) + "...";
    }

    // ==================== SET HISTORICAL DATES (12 months) ====================
    private void setHistoricalDates() throws Exception {
        List<Publication> publications = entityManager
                .createQuery("SELECT p FROM Publication p", Publication.class)
                .getResultList();
        
        LocalDateTime now = LocalDateTime.now();
        
        for (int i = 0; i < publications.size(); i++) {
            Publication pub = publications.get(i);
            // Spread publications over 12 months
            int daysAgo = (i * 365) / publications.size(); // Linear distribution
            daysAgo += random.nextInt(30) - 15; // Add some randomness
            daysAgo = Math.max(0, Math.min(365, daysAgo));
            
            LocalDateTime historicalDate = now.minusDays(daysAgo);
            pub.setCreatedAt(historicalDate);
        }
        
        logger.info("✓ Set historical dates for publications (spanning 12 months)");
    }

    // ==================== ASSIGN TAGS TO PUBLICATIONS ====================
    private void assignTagsToPublications() throws Exception {
        List<Publication> publications = entityManager
                .createQuery("SELECT p FROM Publication p", Publication.class)
                .getResultList();
        List<Tag> tags = entityManager
                .createQuery("SELECT t FROM Tag t", Tag.class)
                .getResultList();

        int totalAssignments = 0;
        for (Publication pub : publications) {
            int numTags = 2 + random.nextInt(4); // 2-5 tags
            for (int i = 0; i < numTags; i++) {
                Tag randomTag = tags.get(random.nextInt(tags.size()));
                if (!pub.getTags().contains(randomTag)) {
                    pub.addTag(randomTag);
                    totalAssignments++;
                }
            }
        }
        logger.info("✓ Assigned " + totalAssignments + " tags to publications");
    }

    // ==================== COMMENTS (3000+ comments) ====================
    private void createComments() throws Exception {
        String[] commentTemplates = {
            "Excelente trabalho! Muito relevante para a nossa investigacao.",
            "Interessante abordagem metodologica. Vou aplicar no meu projeto.",
            "Seria util explorar mais a aplicacao pratica destes conceitos.",
            "Otima revisao bibliografica. Referencias muito completas.",
            "Resultados promissores! Parabens pela investigacao.",
            "Tenho algumas duvidas sobre a metodologia utilizada.",
            "Parabens pela clareza na exposicao dos resultados.",
            "Este paper complementa o trabalho que temos desenvolvido.",
            "Os dados apresentados sao muito interessantes.",
            "Recomendo a todos os membros do grupo de investigacao.",
            "Precisamos discutir isto na proxima reuniao.",
            "A analise estatistica esta muito bem fundamentada.",
            "Seria possivel partilhar o dataset utilizado?",
            "Concordo com as conclusoes apresentadas.",
            "Adorei a forma como explicaram os conceitos tecnicos.",
            "Este trabalho abre novas possibilidades de investigacao.",
            "A introducao esta muito bem escrita e contextualizada.",
            "As figuras e graficos facilitam muito a compreensao.",
            "Excelente contribuicao para o estado da arte.",
            "Vou citar este trabalho na minha proxima publicacao.",
            "Gostava de saber mais sobre a implementacao pratica.",
            "Os resultados experimentais sao convincentes.",
            "Muito bom trabalho de investigacao!",
            "Achei a metodologia muito bem estruturada.",
            "Este e um contributo importante para a area."
        };

        List<Publication> publications = entityManager
                .createQuery("SELECT p FROM Publication p", Publication.class)
                .getResultList();
        List<Collaborator> collaborators = entityManager
                .createQuery("SELECT c FROM Collaborator c WHERE c.active = true", Collaborator.class)
                .getResultList();

        logger.info("Creating 3000+ comments...");
        int commentCount = 0;
        LocalDateTime now = LocalDateTime.now();
        
        for (Publication pub : publications) {
            int numComments = 4 + random.nextInt(5); // 4-8 comments per publication
            for (int i = 0; i < numComments; i++) {
                Collaborator author = collaborators.get(random.nextInt(collaborators.size()));
                String text = commentTemplates[random.nextInt(commentTemplates.length)];

                try {
                    Comment comment = new Comment(text, pub, author);
                    // Set historical date (after publication date)
                    int daysAfterPub = random.nextInt(30) + 1;
                    LocalDateTime commentDate = pub.getCreatedAt().plusDays(daysAfterPub);
                    if (commentDate.isAfter(now)) commentDate = now.minusDays(random.nextInt(7));
                    
                    entityManager.persist(comment);
                    setCreatedAt(comment, commentDate);
                    pub.addComment(comment);
                    commentCount++;
                } catch (Exception e) {
                    // Skip on error
                }
            }
        }
        logger.info("✓ Created " + commentCount + " comments with historical dates");
    }

    // ==================== RATINGS (2500+ ratings) ====================
    private void createRatings() throws Exception {
        List<Publication> publications = entityManager
                .createQuery("SELECT p FROM Publication p", Publication.class)
                .getResultList();
        List<Collaborator> collaborators = entityManager
                .createQuery("SELECT c FROM Collaborator c WHERE c.active = true", Collaborator.class)
                .getResultList();

        logger.info("Creating 2500+ ratings...");
        int ratingCount = 0;
        
        for (Publication pub : publications) {
            int numRatings = 3 + random.nextInt(5); // 3-7 ratings per publication
            Set<String> usersWhoRated = new HashSet<>();
            
            for (int i = 0; i < numRatings; i++) {
                Collaborator user = collaborators.get(random.nextInt(collaborators.size()));
                
                if (pub.getAuthors().contains(user)) continue;
                if (usersWhoRated.contains(user.getUsername())) continue;
                
                // Weighted towards higher ratings (realistic)
                int value = 3 + random.nextInt(3); // 3-5
                if (random.nextDouble() > 0.4) value = Math.min(5, value + 1);

                try {
                    ratingBean.createOrUpdate(pub.getId(), user.getUsername(), value);
                    usersWhoRated.add(user.getUsername());
                    ratingCount++;
                } catch (Exception e) {
                    // Skip on error
                }
            }
        }
        logger.info("✓ Created " + ratingCount + " ratings");
    }

    // ==================== SUBSCRIPTIONS (400+ subscriptions) ====================
    private void createSubscriptions() throws Exception {
        List<Collaborator> collaborators = entityManager
                .createQuery("SELECT c FROM Collaborator c WHERE c.active = true", Collaborator.class)
                .getResultList();
        List<Tag> tags = entityManager
                .createQuery("SELECT t FROM Tag t", Tag.class)
                .getResultList();

        int subCount = 0;
        for (Collaborator c : collaborators) {
            int numSubs = 2 + random.nextInt(4); // 2-5 subscriptions
            for (int i = 0; i < numSubs; i++) {
                Tag randomTag = tags.get(random.nextInt(tags.size()));
                if (!c.getSubscriptions().contains(randomTag)) {
                    c.addSubscription(randomTag);
                    subCount++;
                }
            }
        }
        logger.info("✓ Created " + subCount + " tag subscriptions");
    }

    // ==================== SET PUBLICATION VISIBILITY ====================
    private void setPublicationVisibility() throws Exception {
        List<Publication> publications = entityManager
                .createQuery("SELECT p FROM Publication p", Publication.class)
                .getResultList();

        int hiddenCount = 0;
        int commentsDisabled = 0;
        
        for (int i = 0; i < publications.size(); i++) {
            Publication pub = publications.get(i);
            
            if (i % 12 == 0) { // ~8% hidden
                pub.setVisible(false);
                hiddenCount++;
            }
            
            if (i % 8 == 0) { // ~12% comments disabled
                pub.setDisableComments(true);
                commentsDisabled++;
            }
        }
        
        logger.info("✓ Set " + hiddenCount + " hidden, " + commentsDisabled + " comments disabled");
    }
    
    // Helper to set createdAt via reflection (bypassing @CreationTimestamp)
    private void setCreatedAt(Object entity, LocalDateTime date) {
        try {
            Field field = entity.getClass().getDeclaredField("createdAt");
            field.setAccessible(true);
            field.set(entity, date);
        } catch (Exception e) {
            // Ignore
        }
    }
}
