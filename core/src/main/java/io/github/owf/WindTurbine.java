package io.github.owf;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Vector3;

public class WindTurbine {
    private ModelInstance instanceTower;
    private ModelInstance instanceNacelle;
    private ModelInstance[] blades;
    private float currentAngle;
    private float rotationSpeed;
    private Vector3 position;

    public WindTurbine(Model towerModel,Model nacelleModel, Model bladeModel, float x, float z, float startAngle, float speed) {
        this.position = new Vector3(x, 0, z);
        this.currentAngle = startAngle;
        this.rotationSpeed = speed;

        // Tworzymy instancje na podstawie przesłanych modeli
        this.instanceTower = new ModelInstance(towerModel);
        this.instanceNacelle = new ModelInstance(nacelleModel);
        this.blades = new ModelInstance[3];
        for (int i = 0; i < 3; i++) {
            this.blades[i] = new ModelInstance(bladeModel);
        }

        // Ustawiamy maszt raz, bo on się nie rusza
        instanceTower.transform.setToTranslation(position.x, 11.5f, position.z);
        instanceNacelle.transform.setToTranslation(position.x, 23f, position.z - 0.9f);
    }

    public void update(float deltaTime) {
        // deltaTime to czas od ostatniej klatki, dzięki temu ruch jest płynny
        currentAngle += rotationSpeed * deltaTime;
    }

    public void render(ModelBatch batch, Environment env) {
        // 1. Renderuj maszt
        batch.render(instanceTower, env);
        batch.render(instanceNacelle, env);

        // 2. Renderuj i animuj łopaty
        for (int i = 0; i < 3; i++) {
            // Ustawiamy na szczycie wieży (20f to wysokość)
            blades[i].transform.setToTranslation(position.x, 23f, position.z);
            // Obracamy wokół osi Z
            blades[i].transform.rotate(0, 0, 1, currentAngle + (i * 120));
            // Przesuwamy, by punkt obrotu był na dole łopaty
            blades[i].transform.translate(0, 5.5f, 0);

            batch.render(blades[i], env);
        }
    }
}
