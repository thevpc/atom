package net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view;

import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import net.thevpc.gaming.atom.debug.DebugLayer;
import net.thevpc.gaming.atom.engine.SpriteFilter;
import net.thevpc.gaming.atom.model.*;
import net.thevpc.gaming.atom.model.armors.InvincibleSpriteArmor;
import net.thevpc.gaming.atom.model.armors.LevelSpriteArmor;
import net.thevpc.gaming.atom.model.weapons.gun.Bullet;
import net.thevpc.gaming.atom.model.weapons.gun.GunWeapon;
import net.thevpc.gaming.atom.model.weapons.intelligun.SmartBullet;
import net.thevpc.gaming.atom.model.weapons.intelligun.SmartGunWeapon;
import net.thevpc.gaming.atom.model.weapons.knife.KnifeWeapon;
import net.thevpc.gaming.atom.presentation.Alignment;
import net.thevpc.gaming.atom.presentation.DefaultScene;
import net.thevpc.gaming.atom.presentation.DefaultImageProducer;
import net.thevpc.gaming.atom.presentation.armors.InvincibleArmorView;
import net.thevpc.gaming.atom.presentation.armors.LevelArmorView;
import net.thevpc.gaming.atom.presentation.components.MiniMap;
import net.thevpc.gaming.atom.presentation.components.SLabel;
import net.thevpc.gaming.atom.presentation.components.SceneComponentState;
import net.thevpc.gaming.atom.presentation.components.TextStyle;
import net.thevpc.gaming.atom.presentation.dashboard.GunView;
import net.thevpc.gaming.atom.presentation.dashboard.KnifeView;
import net.thevpc.gaming.atom.presentation.dashboard.SmartGunView;
import net.thevpc.gaming.atom.presentation.layers.BordersScrollLayer;
import net.thevpc.gaming.atom.presentation.layers.FillScreenColorLayer;
import net.thevpc.gaming.atom.presentation.layers.Layer;
import net.thevpc.gaming.atom.presentation.layers.SpritesSelectionLayer;
import net.thevpc.gaming.atom.presentation.weapons.BulletView;
import net.thevpc.gaming.atom.examples.soussecraft.hello.business.WelcomeEngine;
import net.thevpc.gaming.atom.examples.soussecraft.hello.model.AppRole;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngine;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineClient;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.GamePhase;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.AttackLocationIndicator;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GatherLocationIndicator;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.resources.Minerals;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.resources.Woods;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.structures.Atomium;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.structures.CommandCenter;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.etc.AttackLocationIndicatorView;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.etc.GatherLocationIndicatorView;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.etc.GotoLocationIndicatorView;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.layers.CraftHudLayer;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.layers.DetailsComponent;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.layers.ScoreLayer;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.resources.MineralsView;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.resources.WoodsView;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.structures.AtomiumView;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.structures.CommandCenterView;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.units.WorkerView;

/**
 * @author Taha Ben Salah (taha.bensalah@gmail.com) @creationtime 5 dec. 2006
 * 11:30:31
 */
public class MainScene extends DefaultScene {

    private SLabel message = new SLabel("");
    private GamePhase displayedPhase;
    /**
     * Seul Constructeur de la classe l'indexe du joueur sert entre autre a
     * savoir par exemple quelle couleur attribuer au sprite du joueur
     *
     */
    public MainScene() {
        //taille d'un tile (motif) en pixels
        super(15, 15);
        setImageProducer(new DefaultImageProducer(TerrainImages.create()));
        //vue 3D simulee
        setIsometric(true);
        setStaticBoardCacheEnabled(true);

        //seule une zone de 50% de largeur et de longeur est visible (donc nessite un ascenceur)
        getCamera().setBounds(new RatioBox(0,0,0.75f, 0.6f));

        addSpriteViews();

        MainController controls = new MainController();
        addDashboard(controls);

        addGameLayers();

//        addDebugLayers();

        addController(controls);

        Font verdana24B = new Font("verdana", Font.BOLD, 24);

        message.setAlignment(Alignment.CENTER);
        message.setTextStyle(SceneComponentState.DEFAULT, new TextStyle("default")
                .setForeColor(Color.WHITE)
                .setFont(verdana24B)
                .setBlinkPeriod(10)
        );
        message.setVisible(false);
        addComponent(message, null, Layer.SCREEN_FRONTEND_LAYER);


    }

    @Override
    protected void sceneStarted() {
        ViewBox vp = getCamera().getViewPort();
        message.setBounds(new ViewBox(vp.getX(), vp.getY() + vp.getHeight() * 2 / 3, vp.getWidth(), vp.getHeight() / 3));
        MainEngine e = getSceneEngine();
        Player p = getControlPlayer();
        if (p == null && !(e instanceof MainEngineClient) && !e.getPlayers().isEmpty()) {
            p = e.getPlayers().iterator().next();
        }
        if (p != null) playerIdentified(p.getId());
        GamePhase phase = e.getGamePhase();
        if (phase != null) {
            phaseChanged(phase);
            displayedPhase = phase;
        }

        getModel().addPropertyChangeListener("controlPlayer", new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                playerIdentified((Integer) evt.getNewValue());
            }
        });
        //TODO fix me
        getModel().addPropertyChangeListener("gamePhase", new PropertyChangeListener() {

            public void propertyChange(PropertyChangeEvent evt) {
                phaseChanged((GamePhase) evt.getNewValue());
            }
        });
    }

    @Override
    protected void update() {
        MainEngine engine = getSceneEngine();
        if (engine == null || engine.getGameEngine() == null) return;
        if (getControlPlayer() == null) {
            if (engine instanceof MainEngineClient) {
                Integer playerId = engine.getGameEngine().getProperties()
                        .getProperty(MainEngineClient.CONTROL_PLAYER_ID);
                if (playerId != null && engine.getPlayer(playerId) != null) playerIdentified(playerId);
            } else if (!engine.getPlayers().isEmpty()) {
                playerIdentified(engine.getPlayers().iterator().next().getId());
            }
        }
        GamePhase phase = engine.getGamePhase();
        if (phase != null && phase != displayedPhase) {
            displayedPhase = phase;
            phaseChanged(phase);
        }
    }

    private void phaseChanged(GamePhase phase) {
        MainEngine model = getSceneEngine();
        switch (phase) {
            case CONNECTING: {
                //WelcomeModel wmodel = getSceneEngine().getGameEngine().getSceneEngine("welcome").getModel();
                if (isServer()) {
                    message.setText("Waiting for clients...");
                } else {
                    message.setText("Waiting for server...");
                }
                message.setVisible(true);
                break;
            }
            case STARING: {
                message.setText((model.getPlayers().size() - 1) + " player(s) joined game. press SPACE to start...");
                message.setVisible(true);
                break;
            }
            case STARTED: {
                message.setVisible(false);
                centerToPlayer();
                break;
            }
        }
    }

    private void playerIdentified(int player) {
        resetControlPlayers();
        addControlPlayer(player);
        message.setText("Waiting for players...");
        message.setVisible(true);
    }

    private void centerToPlayer() {
        if (getControlPlayer() == null) return;
        switch (getControlPlayer().getId()) {
            case 1: {
                getCamera().moveTo(new RatioPoint(0, 0));
                break;
            }
            case 2: {
                getCamera().moveTo(new RatioPoint(0.5f, 0));
                break;
            }
            case 3: {
                getCamera().moveTo(new RatioPoint(0, 0.5f));
                break;
            }
            case 4: {
                getCamera().moveTo(new RatioPoint(0.5f, 0.5f));
                break;
            }
        }
    }

    public boolean isServer() {
        //server is always the first
        WelcomeEngine scene = (WelcomeEngine) getSceneEngine().getGameEngine().getSceneEngine("welcome");
        return scene.getRole() == AppRole.HOST_GAME || scene.getRole() == AppRole.LOCAL_GAME;
    }

    /**
     * association entre modeles et vues
     */
    private void addSpriteViews() {
        setSpriteView(SpriteFilter.byType(Bullet.class), upright(new BulletView()));
        setSpriteView(SpriteFilter.byType(Worker.class), upright(new WorkerView()));

        setSpriteView(SpriteFilter.byType(Minerals.class), upright(new MineralsView()));
        setSpriteView(SpriteFilter.byType(Woods.class), upright(new WoodsView()));

        setSpriteView(SpriteFilter.byType(CommandCenter.class), upright(new CommandCenterView()));
        setSpriteView(SpriteFilter.byType(Atomium.class), upright(new AtomiumView()));

        setSpriteView(SpriteFilter.byType(GotoLocationIndicator.class), upright(new GotoLocationIndicatorView()));
        setSpriteView(SpriteFilter.byType(AttackLocationIndicator.class), upright(new AttackLocationIndicatorView()));
        setSpriteView(SpriteFilter.byType(GatherLocationIndicator.class), upright(new GatherLocationIndicatorView()));
    }

    private static <T extends net.thevpc.gaming.atom.presentation.DefaultSpriteView> T upright(T view) {
        view.setIsometric(false);
        return view;
    }

    private void addDashboard(MainController controls) {
        setViewBinding(KnifeWeapon.class, new KnifeView());
        setViewBinding(GunWeapon.class, new GunView());
        setViewBinding(Bullet.class, new BulletView());
        setViewBinding(SmartBullet.class, new BulletView());
        setViewBinding(SmartGunWeapon.class, new SmartGunView());
        setViewBinding(LevelSpriteArmor.class, new LevelArmorView());
        setViewBinding(InvincibleSpriteArmor.class, new InvincibleArmorView());
        addLayer(new CraftHudLayer(controls));
    }

    /**
     * definition de toutes les couches du jeu (depuis l'arriere plan jusqu'à la
     * couche de score)
     */
    private void addGameLayers() {
        //ecran noir
        addLayer(new FillScreenColorLayer(Color.BLACK));

        //affichage du score
        addLayer(new ScoreLayer());

        // definition de l'arriere plan (les motifs, tiles⁾
//        try {
//
//            addLayer(new CellMapLayer(
//                    //MAP FILE
//                    getClass().getResource("../../model/" + MainModel.BACKGROUND_ID + ".map"),
//                    //IMAGE FILE
//                    getClass().getResource(MainModel.BACKGROUND_ID + ".png")));
//        } catch (IOException ex) {
//            throw new IllegalArgumentException("Should never happen, perhaps bad map file");
//        }



        //affichage des sprites en selection
        addLayer(new SpritesSelectionLayer());

        //definition de la zone de scrolling par les bords
        addLayer(new BordersScrollLayer());


//        addAreaLayer(new BlackBoardLayer());

        //ne plus afficher la background
//        removeAreaLayer(new BackgroundLayer());
    }

    private void addDebugLayers() {
        //*******************************
        // information de debuggage
        //*******************************


        //affichage des chemins
        addLayer(new DebugLayer(true));

        //afficher la zone de detection du scrolling
//        addLayer(new DebugBordersScrollZonesLayer());

        //afficher la grille des tiles
//        addLayer(new DebugTilesGridLayer());

        //afficher la grille des tiles
//        addLayer(new DebugLastClickedTileLayer());

        //afficher les murs
//        addLayer(new DebugWallsLayer());

        //afficher des infos sur les sprites
//        addLayer(new DebugSpritesLocationCellsLayer());
//        addLayer(new DebugSpritesLocationTextLayer());

    }
}
