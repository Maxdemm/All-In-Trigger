package com.allInTrigger.view.room;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.allInTrigger.view.model.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RoomView {
    private ShapeRenderer shapeRenderer;
    private List<WallView> walls;
    private List<DoorView> doors;
    private List<Rectangle> floorAreas;
    private List<Vector2> torches;
    private List<Vector2> crates;
    private Random random;

    public RoomView() {
        shapeRenderer = new ShapeRenderer();
        walls = new ArrayList<>();
        doors = new ArrayList<>();
        floorAreas = new ArrayList<>();
        torches = new ArrayList<>();
        crates = new ArrayList<>();
        random = new Random();
    }

    public void generateDynamicInfrastructure(List<Room> rooms, float spacing) {
        walls.clear();
        doors.clear();
        floorAreas.clear();
        torches.clear();
        crates.clear();

        float t = 15f; // Товщина стін
        float dSize = 80f; // Розмір дверей

        for (Room r : rooms) {
            float rx = r.bounds.x;
            float ry = r.bounds.y;
            float rw = r.bounds.width;
            float rh = r.bounds.height;
            float cx = rx + rw / 2f; // Центр кімнати X
            float cy = ry + rh / 2f; // Центр кімнати Y

            floorAreas.add(new Rectangle(rx, ry, rw, rh));

            // Декорації
            float offset = 45f;
            torches.add(new Vector2(rx + offset, ry + offset));
            torches.add(new Vector2(rx + rw - offset, ry + offset));
            torches.add(new Vector2(rx + offset, ry + rh - offset));
            torches.add(new Vector2(rx + rw - offset, ry + rh - offset));

            if (r.id != -1 && !r.isExitPortal && !r.isEmptyZenRoom) {
                int numCrates = random.nextInt(r.isLarge ? 8 : 4);
                for (int i = 0; i < numCrates; i++) {
                    crates.add(new Vector2(cx + (random.nextFloat() - 0.5f) * (rw - 160f),
                        cy + (random.nextFloat() - 0.5f) * (rh - 160f)));
                }
            }

            boolean hasTop = false, hasBot = false, hasLeft = false, hasRight = false;
            Room topR = null, rightR = null;

            for (Room other : rooms) {
                if (other.gridX == r.gridX && other.gridY == r.gridY + 1) { hasTop = true; topR = other; }
                if (other.gridX == r.gridX && other.gridY == r.gridY - 1) { hasBot = true; }
                if (other.gridX == r.gridX + 1 && other.gridY == r.gridY) { hasRight = true; rightR = other; }
                if (other.gridX == r.gridX - 1 && other.gridY == r.gridY) { hasLeft = true; }
            }

            // ВЕРХНЯ СТІНА
            if (hasTop) {
                walls.add(new WallView(rx, ry + rh - t, (rw - dSize)/2, t));
                walls.add(new WallView(cx + dSize/2, ry + rh - t, (rw - dSize)/2, t));
                DoorView d = new DoorView(cx - dSize/2, ry + rh - t, dSize, t);
                d.setOpen(true); doors.add(d);

                // Коридор вгору (малюємо тільки один раз від нижньої до верхньої)
                float corridorH = topR.bounds.y - (ry + rh);
                floorAreas.add(new Rectangle(cx - dSize/2, ry + rh, dSize, corridorH));
                walls.add(new WallView(cx - dSize/2 - t, ry + rh, t, corridorH));
                walls.add(new WallView(cx + dSize/2, ry + rh, t, corridorH));
            } else {
                walls.add(new WallView(rx, ry + rh - t, rw, t));
            }

            // ПРАВА СТІНА
            if (hasRight) {
                walls.add(new WallView(rx + rw - t, ry, t, (rh - dSize)/2));
                walls.add(new WallView(rx + rw - t, cy + dSize/2, t, (rh - dSize)/2));
                DoorView d = new DoorView(rx + rw - t, cy - dSize/2, t, dSize);
                d.setOpen(true); doors.add(d);

                // Коридор вправо
                float corridorW = rightR.bounds.x - (rx + rw);
                floorAreas.add(new Rectangle(rx + rw, cy - dSize/2, corridorW, dSize));
                walls.add(new WallView(rx + rw, cy - dSize/2 - t, corridorW, t));
                walls.add(new WallView(rx + rw, cy + dSize/2, corridorW, t));
            } else {
                walls.add(new WallView(rx + rw - t, ry, t, rh));
            }

            // НИЖНЯ СТІНА
            if (hasBot) {
                walls.add(new WallView(rx, ry, (rw - dSize)/2, t));
                walls.add(new WallView(cx + dSize/2, ry, (rw - dSize)/2, t));
                DoorView d = new DoorView(cx - dSize/2, ry, dSize, t);
                d.setOpen(true); doors.add(d);
            } else {
                walls.add(new WallView(rx, ry, rw, t));
            }

            // ЛІВА СТІНА
            if (hasLeft) {
                walls.add(new WallView(rx, ry, t, (rh - dSize)/2));
                walls.add(new WallView(rx, cy + dSize/2, t, (rh - dSize)/2));
                DoorView d = new DoorView(rx, cy - dSize/2, t, dSize);
                d.setOpen(true); doors.add(d);
            } else {
                walls.add(new WallView(rx, ry, t, rh));
            }
        }
    }

    public void render(SpriteBatch batch, float time) {
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0.11f, 0.11f, 0.14f, 1f);
        for (Rectangle area : floorAreas) shapeRenderer.rect(area.x, area.y, area.width, area.height);

        shapeRenderer.setColor(0.14f, 0.14f, 0.18f, 0.6f);
        for (Rectangle area : floorAreas) {
            for (float x = area.x; x <= area.x + area.width; x += 50) shapeRenderer.rect(x, area.y, 1.5f, area.height);
            for (float y = area.y; y <= area.y + area.height; y += 50) shapeRenderer.rect(area.x, y, area.width, 1.5f);
        }

        int torchIndex = 0;
        for (Vector2 torchPos : torches) {
            draw3DTorch(torchPos.x, torchPos.y, time, torchIndex * 0.5f);
            torchIndex++;
        }
        for (Vector2 cratePos : crates) drawVolumetricCrate(cratePos.x, cratePos.y);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        for (DoorView door : doors) door.render(batch, time);
        for (WallView wall : walls) wall.render(batch);
    }

    private void draw3DTorch(float x, float y, float time, float phaseOffset) {
        float flicker = (float) Math.sin(time * 6f + phaseOffset) * 4f;
        shapeRenderer.setColor(1f, 0.55f, 0.1f, 0.04f);
        shapeRenderer.circle(x, y + 15, 65 + flicker);
        shapeRenderer.setColor(1f, 0.4f, 0.05f, 0.09f);
        shapeRenderer.circle(x, y + 15, 40 + flicker * 0.6f);
        shapeRenderer.setColor(1f, 0.25f, 0.0f, 0.16f);
        shapeRenderer.circle(x, y + 15, 20 + flicker * 0.3f);
        shapeRenderer.setColor(0.22f, 0.22f, 0.26f, 1f);
        shapeRenderer.rect(x - 6, y, 12, 20);
        shapeRenderer.setColor(0.35f, 0.35f, 0.4f, 1f);
        shapeRenderer.rect(x - 8, y + 20, 16, 4);
        shapeRenderer.setColor(0.9f, 0.25f, 0f, 1f);
        shapeRenderer.triangle(x - 5, y + 24, x + 5, y + 24, x, y + 36 + flicker);
        shapeRenderer.setColor(1f, 0.85f, 0.2f, 1f);
        shapeRenderer.triangle(x - 2.5f, y + 24, x + 2.5f, y + 24, x, y + 31 + flicker * 0.5f);
    }

    private void drawVolumetricCrate(float x, float y) {
        shapeRenderer.setColor(0, 0, 0, 0.35f);
        shapeRenderer.ellipse(x - 2, y - 4, 30, 10);
        shapeRenderer.setColor(0.4f, 0.22f, 0.08f, 1f);
        shapeRenderer.rect(x, y, 26, 20);
        shapeRenderer.setColor(0.58f, 0.34f, 0.15f, 1f);
        shapeRenderer.rect(x, y + 20, 26, 8);
        shapeRenderer.setColor(0.28f, 0.15f, 0.05f, 1f);
        shapeRenderer.rect(x + 3, y, 3, 20);
        shapeRenderer.rect(x + 20, y, 3, 20);
    }

    public List<WallView> getWalls() { return walls; }
    public List<DoorView> getDoors() { return doors; }

    public void dispose() {
        shapeRenderer.dispose();
        for (WallView wall : walls) wall.dispose();
        for (DoorView door : doors) door.dispose();
    }
}
