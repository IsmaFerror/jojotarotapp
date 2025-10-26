package com.jojotarot;

import java.io.InputStream; // Necesario para el try-catch de imágenes
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {

    // --- Variables de la Baraja ---
    private List<Stand> standDeck;
    private Random random = new Random();
    private double totalWeight = 0;
    private Set<String> unlockedStands = new HashSet<>();
    private Map<Rarity, Integer> rarityTotals = new EnumMap<>(Rarity.class);

    // --- Elementos de la GUI ---
    private StackPane root;
    private VBox mainMenu;
    private VBox standCard;
    private Button tarotButton;
    private Button backButton = new Button("SACAR OTRA CARTA");

    // --- Elementos del Contador ---
    private VBox collectionBox;
    private Label legendaryCounter = new Label();
    private Label epicCounter = new Label();
    private Label rareCounter = new Label();
    private Label commonCounter = new Label();
    private Label totalCounter = new Label();

    // --- Elementos de la Ficha del Stand ---
    private ImageView standImageView = new ImageView();
    private Label standNameLabel = new Label();
    private Label standRarityLabel = new Label();
    private Label standDescriptionLabel = new Label();
    private Label standAbilitiesTitle = new Label("Habilidades");
    private Label standAbilitiesLabel = new Label();

    // --- Elementos para la animación de suspenso ---
    private StackPane suspenseCardContainer;
    private ImageView suspenseBackImage;
    private ImageView suspenseFrontFaceImage;
    private Region suspenseFrontFaceGlow;

    // --- Variables de animación ---
    private Timeline rainbowAnimation;
    private Animation currentRevealAnimation;
    private boolean currentStandHasTarotCard;

    @Override
    public void start(Stage primaryStage) throws Exception {

        initializeStandDeck();

        // 2. Creamos la "pantalla" del menú principal
        Label titleLabel = new Label("Jojo's Bizarre Tarot");
        titleLabel.setStyle("-fx-font-size: 48px; -fx-text-fill: white; -fx-stroke: black; -fx-stroke-width: 2;");
        tarotButton = new Button("REVELAR STAND");
        tarotButton.setStyle("-fx-font-size: 22px; -fx-background-color: #4B0082; -fx-text-fill: white; -fx-border-color: #DAA520; -fx-border-width: 2;");

        mainMenu = new VBox(50, titleLabel, tarotButton);
        mainMenu.setAlignment(Pos.CENTER);

        // 3. Creamos la Caja de Colección
        Label collectionTitle = new Label("COLECCIÓN");
        collectionTitle.getStyleClass().add("counter-title");
        legendaryCounter.getStyleClass().add("rarity-LEGENDARIO");
        epicCounter.getStyleClass().add("rarity-EPICO");
        rareCounter.getStyleClass().add("rarity-RARO");
        commonCounter.getStyleClass().add("rarity-COMUN");
        totalCounter.getStyleClass().add("counter-label");
        totalCounter.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
        collectionBox = new VBox(collectionTitle, legendaryCounter, epicCounter, rareCounter, commonCounter, totalCounter);
        collectionBox.getStyleClass().add("collection-box");
        mainMenu.getChildren().add(collectionBox);
        updateCollectionCounters();

        // 4. Creamos la "pantalla" de la carta del Stand
        standImageView.setFitHeight(200);
        standImageView.setFitWidth(200);
        standImageView.setPreserveRatio(true);
        standImageView.getStyleClass().add("stand-image");
        standNameLabel.getStyleClass().add("stand-name");
        standRarityLabel.getStyleClass().add("rarity-label");
        standDescriptionLabel.getStyleClass().add("stand-description");
        standAbilitiesTitle.getStyleClass().add("stand-abilities-title");
        standAbilitiesLabel.getStyleClass().add("stand-description");
        backButton.getStyleClass().add("back-button");

        standCard = new VBox(standImageView, standNameLabel, standRarityLabel, standDescriptionLabel, standAbilitiesTitle, standAbilitiesLabel, backButton);
        standCard.setAlignment(Pos.CENTER);
        standCard.getStyleClass().add("stand-card");
        standCard.setVisible(false);

        // 5. Lógica del Botón de Revelar
        tarotButton.setOnAction(event -> {
            tarotButton.setDisable(true);
            Stand standElegido = getRandomStand();
            showStandCard(standElegido);
        });

        // 6. Lógica del Botón "Volver"
        backButton.setOnAction(event -> {
            backButton.setDisable(true);
            hideStandCard();
        });

        // 7. Inicializamos la Animación de Arcoíris
        rainbowAnimation = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(standRarityLabel.textFillProperty(), Color.RED)),
            new KeyFrame(Duration.millis(200), new KeyValue(standRarityLabel.textFillProperty(), Color.ORANGE)),
            new KeyFrame(Duration.millis(400), new KeyValue(standRarityLabel.textFillProperty(), Color.YELLOW)),
            new KeyFrame(Duration.millis(600), new KeyValue(standRarityLabel.textFillProperty(), Color.GREEN)),
            new KeyFrame(Duration.millis(800), new KeyValue(standRarityLabel.textFillProperty(), Color.BLUE)),
            new KeyFrame(Duration.millis(1000), new KeyValue(standRarityLabel.textFillProperty(), Color.INDIGO)),
            new KeyFrame(Duration.millis(1200), new KeyValue(standRarityLabel.textFillProperty(), Color.VIOLET)),
            new KeyFrame(Duration.millis(1400), new KeyValue(standRarityLabel.textFillProperty(), Color.RED))
        );
        rainbowAnimation.setCycleCount(Timeline.INDEFINITE);

        // 8. El Contenedor Principal (root)
        root = new StackPane();

        // --- Inicialización de la Carta de Suspenso ---
        try { // Try-catch para el reverso
            InputStream backStream = getClass().getResourceAsStream("Tarot_Card_Back.png");
            if (backStream == null) {
                 System.err.println("¡ERROR CRÍTICO! No se encontró Tarot_Card_Back.png");
                 // Podrías poner una imagen placeholder o salir
                 suspenseBackImage = new ImageView(); // Imagen vacía
            } else {
                 suspenseBackImage = new ImageView(new Image(backStream));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar Tarot_Card_Back.png: " + e.getMessage());
            suspenseBackImage = new ImageView(); // Imagen vacía en caso de error
        }

        suspenseBackImage.setFitWidth(250);
        suspenseBackImage.setFitHeight(400);

        suspenseFrontFaceImage = new ImageView();
        suspenseFrontFaceImage.setFitWidth(250);
        suspenseFrontFaceImage.setFitHeight(400);
        suspenseFrontFaceImage.setPreserveRatio(true);
        suspenseFrontFaceImage.setVisible(false);

        suspenseFrontFaceGlow = new Region();
        suspenseFrontFaceGlow.setVisible(false);

        suspenseCardContainer = new StackPane(suspenseBackImage, suspenseFrontFaceImage, suspenseFrontFaceGlow);
        suspenseCardContainer.setVisible(false);
        suspenseCardContainer.setOpacity(0.0);

        // Añadimos los elementos al root en el orden correcto (fondo -> suspenso -> carta -> menú)
        root.getChildren().addAll(suspenseCardContainer, standCard, mainMenu);
        // --- Fin de la Inicialización ---

        // 9. La Escena y la Ventana
        Scene scene = new Scene(root, 900, 600);
        String cssPath = getClass().getResource("styles.css").toExternalForm();
        if (cssPath != null) {
             scene.getStylesheets().add(cssPath);
        } else {
             System.err.println("¡ERROR! No se encontró styles.css");
        }
        primaryStage.setTitle("Jojo's Bizarre Tarot");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }


     /**
     * Muestra la carta del Stand con suspenso, giro, resplandor, lógica de rareza/tarot y try-catch.
     */
    private void showStandCard(Stand stand) {
        // --- 1. Paramos animaciones anteriores ---
        if (rainbowAnimation != null) rainbowAnimation.stop();
        if (currentRevealAnimation != null) currentRevealAnimation.stop();
        standRarityLabel.setTextFill(null); // Resetea color de rareza
        suspenseFrontFaceGlow.getStyleClass().removeIf(s -> s.startsWith("glow-")); // Limpiamos glow anterior

        // --- 2. PREPARACIÓN DE LAS CARAS FRONTALES ---
        currentStandHasTarotCard = stand.getTarotCardImagePath() != null;

        // Limpiamos imágenes/glow anteriores
        suspenseFrontFaceImage.setImage(null);
        suspenseFrontFaceGlow.setVisible(false); // Aseguramos que el glow empiece oculto
        suspenseFrontFaceImage.setVisible(false); // Aseguramos que la imagen empiece oculta

        if (currentStandHasTarotCard) {
            try (InputStream stream = getClass().getResourceAsStream(stand.getTarotCardImagePath())) {
                if (stream != null) {
                    suspenseFrontFaceImage.setImage(new Image(stream));
                    // NO la hacemos visible aún
                } else {
                    System.err.println("Error: No se encontró la CARTA DEL TAROT: " + stand.getTarotCardImagePath());
                    currentStandHasTarotCard = false; // Falla -> tratamos como si no tuviera
                }
            } catch (Exception e) {
                System.err.println("Error al cargar CARTA DEL TAROT ("+ stand.getTarotCardImagePath() +"): " + e.getMessage());
                currentStandHasTarotCard = false; // Falla -> tratamos como si no tuviera
            }
        }

        // Si NO tiene carta (o falló al cargar), preparamos el glow APLICANDO CLASES CSS
        if (!currentStandHasTarotCard) {
            suspenseFrontFaceGlow.getStyleClass().clear(); // Limpiamos por si acaso
            suspenseFrontFaceGlow.getStyleClass().addAll("glow-face", "glow-" + stand.getRarity().name()); // Añadimos base + rareza
            // NO lo hacemos visible aún
        }

        // Reseteamos estado visual de la carta de suspenso ANTES de animar
        suspenseBackImage.setVisible(true);
        suspenseCardContainer.setRotationAxis(Rotate.Y_AXIS);
        suspenseCardContainer.setRotate(0);
        suspenseFrontFaceImage.setScaleX(1.0); // Reseteamos espejado
        suspenseFrontFaceGlow.setScaleX(1.0);  // Reseteamos espejado

        // --- 3. Animación de fundido (Fade Out) del menú ---
        FadeTransition fadeOutMenu = new FadeTransition(Duration.millis(300), mainMenu);
        fadeOutMenu.setFromValue(1.0); fadeOutMenu.setToValue(0.0);

        fadeOutMenu.setOnFinished(e_menu -> {
            mainMenu.setVisible(false);

            // --- 4. ANIMACIÓN DE SUSPENSO ---
            suspenseCardContainer.setOpacity(0.0);
            suspenseCardContainer.setVisible(true);

            FadeTransition fadeInSuspense = new FadeTransition(Duration.millis(300), suspenseCardContainer);
            fadeInSuspense.setFromValue(0.0); fadeInSuspense.setToValue(1.0);
            ScaleTransition scaleSuspense = new ScaleTransition(Duration.millis(300), suspenseCardContainer);
            scaleSuspense.setFromX(0.8); scaleSuspense.setFromY(0.8);
            scaleSuspense.setToX(1.0); scaleSuspense.setToY(1.0);
            ParallelTransition entrySuspense = new ParallelTransition(fadeInSuspense, scaleSuspense);

            RotateTransition rotateFirstHalf = new RotateTransition(Duration.millis(300), suspenseCardContainer);
            rotateFirstHalf.setAxis(Rotate.Y_AXIS); rotateFirstHalf.setFromAngle(0); rotateFirstHalf.setToAngle(90);

            RotateTransition rotateSecondHalf = new RotateTransition(Duration.millis(300), suspenseCardContainer);
            rotateSecondHalf.setAxis(Rotate.Y_AXIS); rotateSecondHalf.setFromAngle(90); rotateSecondHalf.setToAngle(180);

            rotateFirstHalf.setOnFinished(e_half -> {
                suspenseBackImage.setVisible(false);
                if (currentStandHasTarotCard && suspenseFrontFaceImage.getImage() != null) { // Mostramos imagen tarot si cargó bien
                    suspenseFrontFaceImage.setScaleX(-1.0); // Espejamos
                    suspenseFrontFaceImage.setVisible(true); // Hacemos visible
                    suspenseFrontFaceGlow.setVisible(false); // Ocultamos glow
                } else { // Si no hay carta o falló, mostramos glow
                    suspenseFrontFaceGlow.setScaleX(-1.0); // Espejamos
                    suspenseFrontFaceGlow.setVisible(true); // Hacemos visible
                    suspenseFrontFaceImage.setVisible(false); // Ocultamos imagen
                }
                rotateSecondHalf.play(); // Continuamos el giro
            });

            rotateSecondHalf.setOnFinished(e_rotate -> {
                PauseTransition dramaticPause = new PauseTransition(Duration.seconds(1)); // Ajusta la pausa aquí

                dramaticPause.setOnFinished(e_pause -> {
                    updateFinalStandCard(stand);
                    Animation baseAnimation = createRevealAnimation();
                    switch (stand.getRarity()) {
                        case EPICO:
                            currentRevealAnimation = new SequentialTransition(baseAnimation, createPulseAnimation(standCard, 1.05, 4));
                            break;
                        case LEGENDARIO:
                            currentRevealAnimation = new SequentialTransition(baseAnimation, createPulseAnimation(standCard, 1.10, 6));
                            rainbowAnimation.play();
                            break;
                        default:
                            currentRevealAnimation = baseAnimation;
                            break;
                    }

                    FadeTransition fadeOutSuspense = new FadeTransition(Duration.millis(200), suspenseCardContainer);
                    fadeOutSuspense.setFromValue(1.0); fadeOutSuspense.setToValue(0.0);
                    fadeOutSuspense.setOnFinished(e_hide_suspense -> {
                        suspenseCardContainer.setVisible(false);
                        standCard.setVisible(true);
                        currentRevealAnimation.play();
                    });
                    fadeOutSuspense.play();
                });
                dramaticPause.play();
            });

            SequentialTransition fullSuspenseAnimation = new SequentialTransition(entrySuspense, rotateFirstHalf);
            fullSuspenseAnimation.play();
        });
        fadeOutMenu.play();
    }


    /**
     * Oculta la carta del Stand y muestra el menú principal.
     */
    private void hideStandCard() {
        // --- 1. DETENEMOS TODAS LAS ANIMACIONES ---
        if (rainbowAnimation != null) rainbowAnimation.stop();
        if (currentRevealAnimation != null) currentRevealAnimation.stop();
        standRarityLabel.setTextFill(null);

        // Reseteamos la carta de suspenso completamente
        suspenseCardContainer.setVisible(false);
        suspenseCardContainer.setOpacity(0.0);
        suspenseCardContainer.setRotate(0);
        suspenseBackImage.setVisible(true);
        suspenseFrontFaceImage.setVisible(false);
        suspenseFrontFaceGlow.setVisible(false);
        suspenseFrontFaceImage.setScaleX(1.0);
        suspenseFrontFaceGlow.setScaleX(1.0);
        suspenseFrontFaceGlow.getStyleClass().clear(); // ¡Limpiamos las clases CSS del glow!

        // --- 2. Animación de salida de la CARTA FINAL (Stand Card) ---
        FadeTransition fadeOutCard = new FadeTransition(Duration.millis(300), standCard);
        fadeOutCard.setFromValue(1.0); fadeOutCard.setToValue(0.0);
        ScaleTransition zoomOutCard = new ScaleTransition(Duration.millis(300), standCard);
        zoomOutCard.setFromX(1.0); zoomOutCard.setFromY(1.0);
        zoomOutCard.setToX(0.0); zoomOutCard.setToY(0.0);
        ParallelTransition hideAnimation = new ParallelTransition(fadeOutCard, zoomOutCard);

        hideAnimation.setOnFinished(e -> {
            standCard.setVisible(false);
            standCard.setScaleX(1.0);
            standCard.setScaleY(1.0);

            // --- 4. Animación de aparición (Fade In) del MENÚ PRINCIPAL ---
            mainMenu.setOpacity(0.0);
            mainMenu.setScaleX(1.0);
            mainMenu.setScaleY(1.0);
            mainMenu.setVisible(true);
            FadeTransition fadeInMenu = new FadeTransition(Duration.millis(400), mainMenu);
            fadeInMenu.setFromValue(0.0); fadeInMenu.setToValue(1.0);
            fadeInMenu.setOnFinished(e_menu -> {
                tarotButton.setDisable(false);
                backButton.setDisable(false);
                updateCollectionCounters();
            });
            fadeInMenu.play();
        });
        hideAnimation.play();
    }

    /**
     * Rellena la carta final del Stand (standCard) con la información.
     * Incluye try-catch para la imagen del Stand.
     */
    private void updateFinalStandCard(Stand stand) {
        unlockedStands.add(stand.getName()); // Guardamos progreso

        // Actualizamos textos
        standNameLabel.setText(stand.getName());
        standRarityLabel.setText(stand.getRarity().getDisplayName());
        standRarityLabel.getStyleClass().removeIf(s -> s.startsWith("rarity-"));
        standRarityLabel.getStyleClass().add("rarity-" + stand.getRarity().name());
        standDescriptionLabel.setText(stand.getDescription());
        standAbilitiesLabel.setText(stand.getAbilities());
        standCard.setScaleX(0.0); // Preparamos para el zoom
        standCard.setScaleY(0.0);

        // Cargamos la imagen del STAND de forma segura
        standImageView.setImage(null); // Limpiamos imagen anterior
        try (InputStream imageStream = getClass().getResourceAsStream(stand.getImagePath())) { // try-with-resources
            if (imageStream != null) {
                standImageView.setImage(new Image(imageStream));
            } else {
                System.err.println("¡ERROR GRAVE! No se pudo encontrar la imagen del STAND: " + stand.getImagePath());
            }
        } catch (Exception e) {
             System.err.println("Error al cargar imagen del STAND ("+ stand.getImagePath() +"): " + e.getMessage());
        }
    }


    /** Crea la animación base de revelado (Zoom + Fade). */
    private Animation createRevealAnimation() {
        FadeTransition fadeInCard = new FadeTransition(Duration.millis(400), standCard);
        fadeInCard.setFromValue(0.0); fadeInCard.setToValue(1.0);
        ScaleTransition zoomInCard = new ScaleTransition(Duration.millis(400), standCard);
        zoomInCard.setFromX(0.0); zoomInCard.setFromY(0.0);
        zoomInCard.setToX(1.0); zoomInCard.setToY(1.0);
        return new ParallelTransition(fadeInCard, zoomInCard);
    }

    /** Crea una animación de pulso. */
    private Animation createPulseAnimation(VBox node, double scale, int cycles) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(150), node);
        pulse.setToX(scale); pulse.setToY(scale);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(cycles);
        return pulse;
    }


    // --- Rellena la baraja con los 57 Stands. ---
    private void initializeStandDeck() {
        standDeck = new ArrayList<>();
        totalWeight = 0;
        for (Rarity r : Rarity.values()) {
            rarityTotals.put(r, 0);
        }

        // --- Nombres de archivo de STANDS y TAROT corregidos ---

        // -- LEGENDARIOS (Con Carta) --
        addStand("Star Platinum", "La Estrella", "stands/Star_Platinum.png", "Stand de Jotaro Kujo. Fuerza, velocidad y precisión sobrehumanas. Puede detener el tiempo.", "Súper Fuerza/Velocidad/Precisión, Star Finger, Detener el Tiempo (The World)", Rarity.LEGENDARIO, "tarot/Star.png");
        addStand("The World", "El Mundo", "stands/The_World.png", "Stand de DIO. Similar a Star Platinum en poder, su habilidad principal es detener el tiempo.", "Súper Fuerza/Velocidad, Detener el Tiempo", Rarity.LEGENDARIO, "tarot/The_World.png");

        // -- LEGENDARIOS (Sin Carta) --
        addStand("King Crimson", "El Rey Carmesí", "stands/King_Crimson.png", "Stand de Diavolo. Puede borrar un fragmento de tiempo y predecir el futuro cercano con Epitaph.", "Borrado de Tiempo, Epitaph (Predicción)", Rarity.LEGENDARIO);

        // -- ÉPICOS (Sin Carta) --
        addStand("Crazy Diamond", "Diamante Loco", "stands/Crazy_Diamond.png", "Stand de Josuke Higashikata. Puede reparar objetos rotos y curar heridas (excepto las propias).", "Restauración/Curación, Súper Fuerza", Rarity.EPICO);
        addStand("Killer Queen", "Reina Asesina", "stands/Killer_Queen.png", "Stand de Yoshikage Kira. Convierte cualquier cosa que toca en una bomba.", "Bomba Primaria (Transmutación), Sheer Heart Attack (Bomba Secundaria), Bites the Dust (Bomba Terciaria)", Rarity.EPICO);
        addStand("Gold Experience", "Experiencia Dorada", "stands/Gold_Experience.png", "Stand de Giorno Giovanna. Puede imbuir vida en objetos inanimados, creando plantas y animales.", "Creación de Vida, Golpes de Exceso de Vida, Detección de Vida", Rarity.EPICO);
        addStand("Purple Haze", "Neblina Púrpura", "stands/Purple_Haze.png", "Stand de Pannacotta Fugo. Libera un virus carnívoro letal de sus cápsulas.", "Virus Carnívoro (Cápsulas)", Rarity.EPICO);
        addStand("Grateful Dead", "Muerte Agradecida", "stands/Grateful_Dead.png", "Stand de Prosciutto. Acelera drásticamente el envejecimiento de todos los seres vivos a su alrededor.", "Envejecimiento Acelerado (por Temperatura Corporal)", Rarity.EPICO);
        addStand("White Album", "Álbum Blanco", "stands/White_Album.png", "Stand de Ghiaccio. Una armadura criocinética que congela todo a temperaturas absolutas.", "Crioquinesis Extrema, Armadura de Hielo, Gently Weeps (Aire Congelado)", Rarity.EPICO);
        addStand("Metallica", "Metallica", "stands/Metallica.png", "Stand de Risotto Nero. Manipula el hierro, especialmente el de la sangre, para crear objetos afilados dentro del cuerpo.", "Manipulación de Hierro (Hemoglobina), Invisibilidad (Camuflaje)", Rarity.EPICO);
        addStand("Sheer Heart Attack", "Ataque Cardíaco Puro", "stands/Sheer_Heart_Attack.png", "Bomba secundaria automática de Killer Queen. Un tanque indestructible que persigue fuentes de calor.", "Persecución por Calor, Indestructibilidad, Explosión", Rarity.EPICO);

        // -- RAROS (Con Carta) --
        addStand("Magician's Red", "El Mago", "stands/Magician_27s_Red.png", "Stand de Muhammad Avdol. Genera y controla llamas intensas.", "Piroquinesis, Detector de Calor (Life Detector), Red Bind (Lazo de Fuego)", Rarity.RARO, "tarot/Magician.png");
        addStand("Hierophant Green", "Hierofante Verde", "stands/Hierophant_Green.png", "Stand de Noriaki Kakyoin. Puede desenrollarse en tentáculos y disparar proyectiles esmeralda.", "Emerald Splash, Barrera de Tentáculos, Control de Marionetas", Rarity.RARO, "tarot/Hierophant.png");
        addStand("Hermit Purple", "Ermitaño Púrpura", "stands/Hermit_Purple.png", "Stand de Joseph Joestar. Se manifiesta como enredaderas espinosas con habilidades psíquicas.", "Fotografía Espiritual, Adivinación (con TV/Arena), Conductividad de Hamon", Rarity.RARO, "tarot/Hermit.png");
        addStand("Silver Chariot", "Carro de Plata", "stands/Silver_Chariot.png", "Stand de Jean Pierre Polnareff. Un caballero rápido y preciso con un estoque.", "Esgrima Veloz, Desprender Armadura (Aumento de Velocidad)", Rarity.RARO, "tarot/Chariot.png");
        addStand("The Fool", "El Loco", "stands/TheFool.png", "Stand de Iggy. Una criatura simple hecha de arena que puede cambiar de forma.", "Control de Arena, Cambio de Forma (Planeador, etc.)", Rarity.RARO, "tarot/The_Fool.png");

        // -- RAROS (Sin Carta) --
        addStand("The Hand", "La Mano", "stands/The_Hand.png", "Stand de Okuyasu Nijimura. Su mano derecha borra el espacio, atrayendo objetos o eliminando materia.", "Borrado Espacial", Rarity.RARO);
        addStand("Heaven's Door", "Puerta del Cielo", "stands/Heaven_Door.png", "Stand de Rohan Kishibe. Convierte a las personas en libros, permitiendo leer sus recuerdos y escribir comandos.", "Convertir en Libro, Escritura de Comandos", Rarity.RARO); // <-- CORREGIDO (sin apóstrofo)
        addStand("Echoes", "Ecos", "stands/Echoes.png", "Stand de Koichi Hirose. Evoluciona en 3 Actos con habilidades sónicas y de peso.", "Act 1 (Sonido), Act 2 (Efecto Onomatopéyico), Act 3 (3 Freeze - Aumento de Peso)", Rarity.RARO);
        addStand("Red Hot Chili Pepper", "Pimiento Rojo Picante", "stands/Red_Hot_Chili_Pepper.png", "Stand de Akira Otoishi. Se alimenta de electricidad para aumentar su poder y velocidad.", "Absorción de Electricidad, Viaje por Cables Eléctricos", Rarity.RARO);
        addStand("Aerosmith", "Aerosmith", "stands/Aerosmith.png", "Stand de Narancia Ghirga. Un avión de combate en miniatura con armamento real.", "Ametralladoras, Bombas, Detector de CO2", Rarity.RARO);
        addStand("Moody Blues", "Blues Sombrío", "stands/Moody_Blues.png", "Stand de Leone Abbacchio. Puede reproducir las acciones pasadas de una persona en un lugar.", "Reproducción Histórica", Rarity.RARO);
        addStand("Sex Pistols", "Pistolas Sexuales", "stands/Sex_Pistols.png", "Stand de Guido Mista. Seis pequeñas entidades que redirigen las balas disparadas por Mista.", "Redirección de Balas", Rarity.RARO);
        addStand("Spice Girl", "Chica Picante", "stands/Spice_Girl.png", "Stand de Trish Una. Puede ablandar cualquier objeto, haciéndolo elástico como la goma.", "Ablandamiento de Objetos", Rarity.RARO);
        addStand("Beach Boy", "Chico de Playa", "stands/Beach_Boy.png", "Stand de Pesci. Una caña de pescar cuyo anzuelo atraviesa objetos para atrapar al objetivo.", "Anzuelo Transdimensional, Detección de Vida", Rarity.RARO);
        addStand("Black Sabbath", "Sabbat Negro", "stands/Black_Sabbath.png", "Stand automático de Polpo. Ataca en las sombras y usa la Flecha para crear usuarios de Stand.", "Ataque en Sombra, Flecha de Stand", Rarity.RARO);
        addStand("Stray Cat", "Gato Callejero", "stands/Stray_Cat.png", "Stand reencarnado de un gato en una planta. Manipula el aire para crear burbujas-proyectil.", "Burbujas de Aire Comprimido, Defensa Aérea", Rarity.RARO);
        addStand("Baby Face", "Cara de Bebé", "stands/Baby_Face.png", "Stand de Melone. Un ordenador que crea un homúnculo capaz de descomponer materia.", "Creación de Homúnculo (con ADN), Descomposición en Cubos", Rarity.RARO);
        addStand("Clash", "Choque", "stands/Clash.png", "Stand de Squalo. Un Stand tiburón que se teletransporta entre cualquier masa de líquido.", "Teletransportación Líquida, Mordisco", Rarity.RARO);
        addStand("Talking Head", "Cabeza Parlante", "stands/Talking_Head.png", "Stand de Tiziano. Se adhiere a la lengua del objetivo, forzándole a decir lo contrario de lo que piensa.", "Forzar Mentiras", Rarity.RARO);
        addStand("Sticky Fingers", "Dedos Pegajosos", "stands/Sticky_Fingers.png", "Stand de Bruno Bucciarati. Crea cremalleras en cualquier superficie, permitiendo dividir o unir objetos.", "Creación de Cremalleras", Rarity.RARO);

        // -- COMUNES (Con Carta) --
        addStand("Tower of Gray", "Torre Gris", "stands/Tower_of_Gray.png", "Stand de Gray Fly. Un escarabajo volador extremadamente rápido y con una lengua afilada.", "Velocidad Extrema, Lengua Afilada", Rarity.COMUN, "tarot/Tower.png");
        addStand("Dark Blue Moon", "Luna Azul Oscura", "stands/Dark_Blue_Moon.png", "Stand del falso Capitán Tennille. Un Stand anfibio especializado en combate acuático.", "Escamas Afiladas, Percebes Parásitos, Vórtice", Rarity.COMUN, "tarot/Moon.png");
        addStand("Strength", "Fuerza", "stands/Strength.png", "Stand de Forever. Un Stand unido a un carguero, que lo controla y lo hace parecer un barco fantasma.", "Control de Barco, Manipulación de Estructura", Rarity.COMUN, "tarot/Strength.png");
        addStand("Ebony Devil", "Demonio de Ébano", "stands/Ebony_Devil.png", "Stand de Devo 'El Maldito'. Posee un muñeco y se vuelve más fuerte cuanto más odia el usuario a su objetivo.", "Posesión de Muñeco, Aumento por Rencor", Rarity.COMUN, "tarot/Devil.png");
        addStand("Hanged Man", "El Colgado", "stands/Hanged_Man.png", "Stand de J. Geil. Un Stand hecho de luz que ataca a través de cualquier superficie reflectante.", "Ataque por Reflejos, Cuchillas de Muñeca", Rarity.COMUN, "tarot/Hanged_Man.png");
        addStand("Emperor", "El Emperador", "stands/Emperor.png", "Stand de Hol Horse. Un Stand en forma de revólver cuyas balas pueden ser redirigidas a voluntad.", "Pistola Stand, Balas Dirigidas", Rarity.COMUN, "tarot/Emperor.png");
        addStand("Empress", "La Emperatriz", "stands/Empress.png", "Stand de Nena. Un parásito de carne que crece rápidamente en el cuerpo del objetivo.", "Parásito Creciente", Rarity.COMUN, "tarot/Empress.png");
        addStand("Wheel of Fortune", "Rueda de la Fortuna", "stands/Wheel_of_Fortune.png", "Stand de ZZ. Se fusiona con un vehículo, transformándolo en un coche monstruoso y agresivo.", "Transformación de Vehículo, Disparos de Gasolina, Cables Eléctricos", Rarity.COMUN, "tarot/Wheel_of_Fortune.png");
        addStand("Justice", "Justicia", "stands/Justice.png", "Stand de Enya Geil. Un Stand de niebla que controla a las personas a través de sus heridas abiertas.", "Control de Marionetas (Niebla), Creación de Ilusiones", Rarity.COMUN, "tarot/Justice.png");
        addStand("Lovers", "Los Amantes", "stands/Lovers.png", "Stand de Steely Dan. Un Stand microscópico que entra en el cerebro y amplifica el daño recibido por el usuario.", "Receptor de Dolor, Esporas de Carne (Control)", Rarity.COMUN, "tarot/Lovers.png");
        addStand("Sun", "El Sol", "stands/Sun.png", "Stand de Arabia Fats. Replica el sol, generando un calor abrasador y disparando rayos de energía.", "Calor Intenso, Rayos Láser", Rarity.COMUN, "tarot/Sun.png");
        addStand("Death Thirteen", "Muerte Trece", "stands/Death_Thirteen.png", "Stand de Mannish Boy. Ataca dentro de los sueños, donde tiene control absoluto.", "Control de Sueños, Guadaña", Rarity.COMUN, "tarot/Death.png");
        addStand("Judgement", "El Juicio", "stands/Judgement.png", "Stand de Cameo. Concede deseos de forma literal y retorcida, creando golems de barro.", "Concesión de Deseos (Falsos), Creación de Golems", Rarity.COMUN, "tarot/Judgement.png");
        addStand("High Priestess", "La Suma Sacerdotisa", "stands/High_Priestess.png", "Stand de Midler. Puede poseer y transformar cualquier objeto inorgánico, especialmente minerales.", "Posesión/Transformación Mineral", Rarity.COMUN, "tarot/High_Priestess.png");

        // -- COMUNES (Sin Carta) --
        addStand("Aqua Necklace", "Collar de Agua", "stands/Aqua_Necklace.png", "Stand de Anjuro Katagiri. Un Stand líquido capaz de cambiar de forma y poseer personas.", "Mimetismo Líquido, Posesión", Rarity.COMUN);
        addStand("Bad Company", "Mala Compañía", "stands/Bad_Company.png", "Stand de Keicho Nijimura. Un ejército en miniatura compuesto por soldados, tanques y helicópteros.", "Ejército en Miniatura (Infantería, Tanques, Helicópteros)", Rarity.COMUN);
        addStand("Pearl Jam", "Mermelada de Perla", "stands/Pearl_Jam.png", "Stand de Tonio Trussardi. Pequeñas criaturas que habitan en la comida y curan dolencias al ser ingeridas.", "Curación Culinaria", Rarity.COMUN);
        addStand("Harvest", "Cosecha", "stands/Harvest.png", "Stand de Shigekiyo 'Shigechi' Yangu. Un enjambre de 500 pequeñas unidades que recolectan objetos.", "Enjambre (500 unidades), Recolección de Objetos, Inyección de Líquidos", Rarity.COMUN);
        addStand("Achtung Baby", "Achtung Baby", "stands/Achtung_Baby.png", "Stand de Shizuka Joestar (un bebé). Vuelve invisible al usuario y su entorno cercano cuando se estresa.", "Invisibilidad (por Estrés)", Rarity.COMUN);
        addStand("Atom Heart Father", "Padre Corazón de Átomo", "stands/Atom_Heart_Father.png", "Stand de Yoshihiro Kira (el fantasma). Atrapa el alma de una persona en una fotografía.", "Prisión Fotográfica, Manipulación dentro de la Foto", Rarity.COMUN);
        addStand("Boy II Man", "Boy II Man", "stands/Boy_II_Man.png", "Stand de Ken Oyanagi. Roba el poder del Stand del oponente al ganar en piedra, papel o tijera.", "Robo de Stand (Janken)", Rarity.COMUN);
        addStand("Enigma", "Enigma", "stands/Enigma.png", "Stand de Terunosuke Miyamoto. Atrapa objetos y personas en papel al descubrir su 'tic' de miedo.", "Sello de Papel (por Miedo)", Rarity.COMUN);
        addStand("Cheap Trick", "Truco Barato", "stands/Cheap_Trick.png", "Stand parásito que se adhiere a la espalda y susurra, matando al usuario si alguien ve su espalda.", "Parásito de Espalda, Muerte por Visión", Rarity.COMUN);
        addStand("Super Fly", "Super Mosca", "stands/Super_Fly.png", "Stand de Toyohiro Kanedaichi. Una torre de transmisión eléctrica que atrapa a una persona dentro.", "Prisión de Torre, Reflejo de Daño (Interior)", Rarity.COMUN);
    }

    /** Sobrecarga de addStand para Stands SIN carta de tarot. */
    private void addStand(String name, String tarot, String img, String desc, String abilities, Rarity rarity) {
        addStand(name, tarot, img, desc, abilities, rarity, null); // Llama al principal con tarotImg = null
    }

    /** Método principal para añadir un Stand (con carta de tarot opcional). */
    private void addStand(String name, String tarot, String img, String desc, String abilities, Rarity rarity, String tarotImg) {
        Stand stand = new Stand(name, tarot, img, desc, abilities, rarity, tarotImg);
        standDeck.add(stand);
        rarityTotals.put(rarity, rarityTotals.get(rarity) + 1); // Suma 1 al total de esa rareza
        totalWeight += rarity.getWeight(); // Suma el peso al total para el sorteo
    }

    /** Sorteo con rareza. */
    private Stand getRandomStand() {
        double randomValue = random.nextDouble() * totalWeight;
        for (Stand stand : standDeck) {
            randomValue -= stand.getRarity().getWeight();
            if (randomValue <= 0) {
                return stand;
            }
        }
        // Fallback (nunca debería ocurrir si totalWeight es correcto)
        return standDeck.get(standDeck.size() - 1);
    }


    /** Actualiza los contadores de la colección. */
    private void updateCollectionCounters() {
        int unlockedLegendary = 0, unlockedEpic = 0, unlockedRare = 0, unlockedCommon = 0;
        for (Stand stand : standDeck) {
            if (unlockedStands.contains(stand.getName())) {
                switch (stand.getRarity()) {
                    case LEGENDARIO: unlockedLegendary++; break;
                    case EPICO: unlockedEpic++; break;
                    case RARO: unlockedRare++; break;
                    case COMUN: unlockedCommon++; break;
                }
            }
        }
        legendaryCounter.setText(String.format("Legendarios: %d / %d", unlockedLegendary, rarityTotals.get(Rarity.LEGENDARIO)));
        epicCounter.setText(String.format("Épicos: %d / %d", unlockedEpic, rarityTotals.get(Rarity.EPICO)));
        rareCounter.setText(String.format("Raros: %d / %d", unlockedRare, rarityTotals.get(Rarity.RARO)));
        commonCounter.setText(String.format("Comunes: %d / %d", unlockedCommon, rarityTotals.get(Rarity.COMUN)));
        totalCounter.setText(String.format("Total: %d / %d", unlockedStands.size(), standDeck.size()));
    }

    public static void main(String[] args) {
        launch(args);
    }
}

