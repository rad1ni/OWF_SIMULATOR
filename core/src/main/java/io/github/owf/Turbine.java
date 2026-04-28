package io.github.owf;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import java.util.ArrayList;
import java.util.List;

public class Turbine implements ApplicationListener {
    public Environment environment;
    public PerspectiveCamera cam;
    public CameraInputController camController;
    public ModelBatch modelBatch;

    // Modele współdzielone przez wszystkie turbiny
    public Model modelTower;
    public Model modelNacelle;
    public Model modelBlade;

    // Lista przechowująca wszystkie turbiny na farmie
    private List<WindTurbine> windFarm;

    @Override
    public void create() {
        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f));
        environment.add(new DirectionalLight().set(0.8f, 0.8f, 0.8f, -1f, -0.8f, -0.2f));

        modelBatch = new ModelBatch();

        cam = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        cam.position.set(500f, 100f, 500f); // Odsunięta kamera, by widzieć farmę
        cam.lookAt(0, 0, 0);
        cam.near = 1f;
        cam.far = 1000f;
        cam.update();

        // 1. Tworzymy modele tylko RAZ
        ModelBuilder modelBuilder = new ModelBuilder();
        modelTower = modelBuilder.createCylinder(0.6f, 23f, 0.6f, 16,
            new Material(ColorAttribute.createDiffuse(Color.LIGHT_GRAY)),
            Usage.Position | Usage.Normal);
        modelNacelle = modelBuilder.createBox(0.8f, 0.8f, 2f,
            new Material(ColorAttribute.createDiffuse(Color.LIGHT_GRAY)),
            Usage.Position | Usage.Normal);

        modelBlade = modelBuilder.createBox(0.4f, 11f, 0.2f,
            new Material(ColorAttribute.createDiffuse(Color.WHITE)),
            Usage.Position | Usage.Normal);

        // 2. Inicjalizujemy farmę
        windFarm = new ArrayList<>();

        // Tworzymy siatkę turbin 3x3
        for (int x = 0; x < 6; x++) {
            for (int z = 0; z < 10; z++) {
                float posX = x * 100f;
                float posZ = z * 100f;
                float randomStartAngle = (float) Math.random() * 360f;
                float rotationSpeed = 40f + (float) Math.random() * 40f; // Różne prędkości

                windFarm.add(new WindTurbine(modelTower, modelNacelle, modelBlade, posX, posZ, randomStartAngle, rotationSpeed));
            }
        }

        camController = new CameraInputController(cam);
        Gdx.input.setInputProcessor(camController);
    }

    @Override
    public void render() {
        camController.update();

        // Czyścimy ekran
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        modelBatch.begin(cam);

        // 3. Aktualizujemy i rysujemy każdą turbinę z listy
        for (WindTurbine wt : windFarm) {
            wt.update(Gdx.graphics.getDeltaTime());
            wt.render(modelBatch, environment);
        }

        modelBatch.end();
    }

    @Override
    public void dispose() {
        modelBatch.dispose();
        modelTower.dispose();
        modelBlade.dispose();
    }

    // Pozostałe metody interfejsu (puste)
    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
}
