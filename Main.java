
package com.fleischwuerfeltd;

import com.jme3.app.SimpleApplication;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.math.Vector2f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.light.DirectionalLight;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.*;
import com.jme3.input.KeyInput;
import com.jme3.input.ChaseCamera;
import com.jme3.math.FastMath;
import com.jme3.input.InputManager;

public class Main extends SimpleApplication {

    private Vector3f cameraTarget = new Vector3f(0, 0, 0);

    private float cameraHeight = 35f;
    private float cameraSpeed = 35f;

    private boolean dragging = false;
    private float lastMouseX;
    private float lastMouseY;

    private Material grass;
    private Material path;
    private Material towerMaterial;

    @Override
    public void simpleInitApp() {

        // Kamera
        flyCam.setEnabled(false);

        cam.setLocation(new Vector3f(0, cameraHeight, 0));
        cam.lookAt(Vector3f.ZERO, Vector3f.UNIT_Z);

        // Hintergrund
        viewPort.setBackgroundColor(
            new ColorRGBA(0.45f, 0.65f, 0.85f, 1f)
        );

        // Beleuchtung
        DirectionalLight sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-1, -2, -1).normalizeLocal());
        rootNode.addLight(sun);

        // Materialien
        grass = createMaterial(
            new ColorRGBA(0.25f, 0.55f, 0.2f, 1f)
        );

        path = createMaterial(
            new ColorRGBA(0.55f, 0.38f, 0.22f, 1f)
        );

        towerMaterial = createMaterial(
            new ColorRGBA(0.15f, 0.4f, 0.9f, 1f)
        );

        // Große Landschaft
        createBox("Grass",
            60, 0.2f, 60,
            0, -0.2f, 0,
            grass
        );

        // Weg
        createPathSegment(-45, -35, 20, 4);
        createPathSegment(-35, -35, 4, 20);
        createPathSegment(-15, -25, 20, 4);
        createPathSegment(-5, -15, 4, 20);
        createPathSegment(5, -5, 20, 4);
        createPathSegment(15, 5, 4, 20);
        createPathSegment(25, 15, 20, 4);
        createPathSegment(35, 25, 4, 20);
        createPathSegment(45, 35, 20, 4);

        // Start und Ziel
        createBox("Spawn", 2, 0.15f, 2,
            -45, 0.05f, -35,
            createMaterial(ColorRGBA.Green));

        createBox("Goal", 2, 0.15f, 2,
            45, 0.05f, 35,
            createMaterial(ColorRGBA.Red));

        // Turmpositionen
        for (int x = -45; x <= 45; x += 10) {
            for (int z = -45; z <= 45; z += 10) {

                // Freie Flächen abseits des Weges
                if (Math.abs(x + 35) < 7 &&
                    Math.abs(z + 35) < 7) continue;

                if (Math.abs(x - 15) < 5 &&
                    Math.abs(z - 5) < 5) continue;

                createTowerSpot(x, z);
            }
        }

        // Kamerasteuerung
        setupCameraControls();

        updateCamera();
    }

    private void setupCameraControls() {

        // Mausbewegung
        inputManager.addMapping("CameraDrag",
            new MouseButtonTrigger(MouseInput.BUTTON_LEFT));

        inputManager.addListener(actionListener, "CameraDrag");

        inputManager.addMapping("ZoomIn",
            new MouseAxisTrigger(MouseInput.AXIS_WHEEL, false));

        inputManager.addMapping("ZoomOut",
            new MouseAxisTrigger(MouseInput.AXIS_WHEEL, true));

        inputManager.addListener(zoomListener,
            "ZoomIn", "ZoomOut");

        // Mittlere Maustaste zum Verschieben
        inputManager.addMapping("Pan",
            new MouseButtonTrigger(MouseInput.BUTTON_MIDDLE));

        inputManager.addListener(actionListener, "Pan");
    }

    private final ActionListener actionListener =
        (name, isPressed, tpf) -> {

            if (name.equals("CameraDrag") ||
                name.equals("Pan")) {

                dragging = isPressed;

                if (dragging) {
                    lastMouseX = inputManager.getCursorPosition().x;
                    lastMouseY = inputManager.getCursorPosition().y;
                }
            }
        };

    private final AnalogListener zoomListener =
        (name, value, tpf) -> {

            if (name.equals("ZoomIn")) {
                cameraHeight -= 3f;
            } else {
                cameraHeight += 3f;
            }

            cameraHeight = FastMath.clamp(
                cameraHeight, 12f, 65f
            );

            updateCamera();
        };

    private void updateCamera() {

    Vector3f offset = new Vector3f(
        -cameraHeight * 0.35f,
        cameraHeight,
        -cameraHeight * 0.35f
    );

    cam.setLocation(cameraTarget.add(offset));

    cam.lookAt(cameraTarget, Vector3f.UNIT_Y);
}

    private Material createMaterial(ColorRGBA color) {
        Material material = new Material(
            assetManager,
            "Common/MatDefs/Misc/Unshaded.j3md"
        );

        material.setColor("Color", color);
        return material;
    }

    private void createBox(
        String name,
        float xSize, float ySize, float zSize,
        float x, float y, float z,
        Material material
    ) {

        Geometry geometry = new Geometry(
            name,
            new Box(xSize, ySize, zSize)
        );

        geometry.setMaterial(material);
        geometry.setLocalTranslation(x, y, z);
        rootNode.attachChild(geometry);
    }

    private void createPathSegment(
        float x, float z,
        float length, float width
    ) {

        createBox(
            "Enemy Path",
            length / 2f, 0.03f, width / 2f,
            x, 0.03f, z,
            path
        );
    }

    private void createTowerSpot(float x, float z) {

        Geometry spot = new Geometry(
            "Tower Placement",
            new Cylinder(12, 12, 0.9f, 0.15f, true)
        );

        spot.setMaterial(towerMaterial);
        spot.setLocalTranslation(x, 0.15f, z);

        rootNode.attachChild(spot);
    }

    @Override
public void simpleUpdate(float tpf) {

    if (dragging) {

        Vector2f mouse = inputManager.getCursorPosition();

        float dx = mouse.x - lastMouseX;
        float dy = mouse.y - lastMouseY;

        // Bewegungsvektoren entsprechend der Kameraperspektive
        Vector3f right = cam.getLeft().negate();
        Vector3f forward = cam.getDirection().clone();

        // Nur horizontale Bewegung berücksichtigen
        right.y = 0;
        forward.y = 0;

        right.normalizeLocal();
        forward.normalizeLocal();

        // Kamerabewegung
        cameraTarget.addLocal(right.mult(-dx * 0.06f));
        cameraTarget.addLocal(forward.mult(dy * 0.06f));

        lastMouseX = (int) mouse.x;
        lastMouseY = (int) mouse.y;

        updateCamera();
    }
}
}
