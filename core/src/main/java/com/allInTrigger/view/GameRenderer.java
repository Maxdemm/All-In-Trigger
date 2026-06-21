package com.allInTrigger.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.allInTrigger.view.player.PlayerView;
import com.allInTrigger.view.enemy.EnemyView;
import com.allInTrigger.view.room.DoorView;
import com.allInTrigger.view.room.RoomView;
import com.allInTrigger.view.room.WallView;

import com.allInTrigger.view.effects.CoinEffectView;
import com.allInTrigger.view.effects.DamageTextView;
import com.allInTrigger.view.effects.ExplosionEffect;
import com.allInTrigger.view.effects.HealTextView;

import com.allInTrigger.view.ui.HUD;
import com.allInTrigger.view.ui.MinimapUI;
import com.allInTrigger.view.ui.SlotMachineUI;
import com.allInTrigger.view.ui.UpgradeUI;
import com.allInTrigger.view.ui.WeaponPanel;
import com.allInTrigger.view.model.*;

import com.allInTrigger.GameSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.allInTrigger.audio.AudioManager;

public class GameRenderer {
    private SpriteBatch batch;
    private ShapeRenderer globalShapeRenderer;
    private OrthographicCamera camera;
    private Matrix4 uiMatrix;
    private BitmapFont gameOverFont;

    private RoomView roomView;
    private PlayerView playerView;
    private EnemyView enemyView;
    private HUD hud;
    private MinimapUI minimapUI;
    private WeaponPanel weaponPanel;
    private UpgradeUI upgradeUI;
    private SlotMachineUI slotMachineUI;
    private Rectangle lockedRoomBounds = null;
    private List<Coin> coins;
    private List<HealthPack> healthPacks;
    private List<LootDrop> lootDrops;

    private List<CoinEffectView> coinEffects;
    private List<DamageTextView> damageTexts;
    private List<ExplosionEffect> explosions;
    private List<HealTextView> healTexts;

    private List<Room> rooms;
    private Room currentRoom;
    private boolean isInRoom = false;
    private boolean roomLocked = false;
    private Weapon currentWeapon;
    private List<Weapon> availableWeapons;
    private List<Bullet> bullets;
    private Random random;
    private float playerX = 250f;
    private float playerY = 200f;
    private final float PLAYER_WIDTH = 32f;
    private final float PLAYER_HEIGHT = 36f;
    private final float PLAYER_SPEED = 300f;
    private int playerMoney = 150;
    private int initialMoney = 150;
    private float moneyShakeAmount = 0f;
    private float moneyShakeTimer = 0f;
    private int currentLevel = 1;
    private float inflationTimer = 0f;

    private float hitSoundCooldown = 0f;

    private boolean isGameOverScreen = false;
    private float gameOverTimer = 0f;
    private boolean isGameClearScreen = false;
    private float gameClearTimer = 0f;

    private float attackVisualTimer = 0f;
    private float camTime = 0;

    private GameSettings gameSettings;
    private final Rectangle nextPlayerBounds = new Rectangle();

    private float lastMoveX = 0f;
    private float lastMoveY = 0f;

    public GameRenderer() {
        batch = new SpriteBatch();
        globalShapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1280, 720);
        uiMatrix = new Matrix4().setToOrtho2D(0, 0, 1280, 720);

        gameOverFont = new BitmapFont();
        gameOverFont.getData().setScale(2.5f);
        roomView = new RoomView();
        playerView = new PlayerView();
        enemyView = new EnemyView();

        hud = new HUD();
        minimapUI = new MinimapUI();
        weaponPanel = new WeaponPanel();
        upgradeUI = new UpgradeUI();
        slotMachineUI = new SlotMachineUI();

        coins = new ArrayList<>();
        healthPacks = new ArrayList<>();
        lootDrops = new ArrayList<>();

        coinEffects = new ArrayList<>();
        damageTexts = new ArrayList<>();
        explosions = new ArrayList<>();
        healTexts = new ArrayList<>();
        rooms = new ArrayList<>();
        bullets = new ArrayList<>();
        availableWeapons = new ArrayList<>();
        random = new Random();

        gameSettings = new GameSettings();
        availableWeapons.add(Weapon.createPistol());
        availableWeapons.add(Weapon.createShotgun());
        availableWeapons.add(Weapon.createRifle());
        availableWeapons.add(Weapon.createMinigun());
        currentWeapon = availableWeapons.get(0);

        initializeRoomsAndEntities();
        AudioManager.playLevelMusic(currentLevel);
    }

    private void initializeRoomsAndEntities() {
        coins.clear();
        healthPacks.clear();
        lootDrops.clear();
        rooms.clear();
        bullets.clear();
        clearAllEffects();

        playerMoney = playerMoney > 0 ? playerMoney : initialMoney;

        int numRooms = 4 + currentLevel;
        List<Vector2> grid = new ArrayList<>();
        Vector2 currentGrid = new Vector2(0, 0);
        grid.add(currentGrid);

        while (grid.size() < numRooms) {
            Vector2 nextGrid = new Vector2(currentGrid);
            int dir = random.nextInt(4);
            if (dir == 0) nextGrid.x += 1;
            else if (dir == 1) nextGrid.x -= 1;
            else if (dir == 2) nextGrid.y += 1;
            else if (dir == 3) nextGrid.y -= 1;

            boolean exists = false;
            for (Vector2 v : grid) {
                if (v.x == nextGrid.x && v.y == nextGrid.y) exists = true;
            }
            if (!exists) grid.add(nextGrid);
            currentGrid = nextGrid;
        }

        float CELL_SIZE = 1000f;
        float spacing = 200f;

        for (int i = 0; i < grid.size(); i++) {
            Vector2 g = grid.get(i);

            boolean isLarge = (i != 0 && random.nextFloat() < 0.25f);
            boolean isZen = (i != 0 && i != grid.size() - 1 && random.nextFloat() < 0.15f);

            float roomSize = 400f;
            if (isLarge || isZen) roomSize = 750f;

            float rx = g.x * CELL_SIZE + (CELL_SIZE - roomSize) / 2f;
            float ry = g.y * CELL_SIZE + (CELL_SIZE - roomSize) / 2f;

            Room r = new Room(i, rx, ry, roomSize, roomSize, currentLevel);
            r.gridX = (int)g.x;
            r.gridY = (int)g.y;
            r.isLarge = isLarge;

            if (i == 0) {
                r.id = -1;
                playerX = rx + roomSize / 2f - PLAYER_WIDTH / 2f;
                playerY = ry + roomSize / 2f - PLAYER_HEIGHT / 2f;
            } else if (i == grid.size() - 1) {
                r.isExitPortal = true;
                spawnWave(r);
            } else if (isZen) {
                r.isEmptyZenRoom = true;
                r.isCleared = true;
                int treeCount = 6 + random.nextInt(4);
                for(int t=0; t<treeCount; t++) {
                    r.trees.add(new Vector2(rx + 100 + random.nextFloat() * 550, ry + 100 + random.nextFloat() * 550));
                }
            } else {
                if (isLarge) {
                    r.maxWaves = 2 + random.nextInt(2);
                    r.baseEnemiesPerWave = 3 + currentLevel;
                } else {
                    r.baseEnemiesPerWave = 2 + currentLevel;
                }
                spawnWave(r);
            }
            rooms.add(r);
        }

        roomView.generateDynamicInfrastructure(rooms, spacing);
    }

    private void spawnWave(Room room) {
        int count = room.baseEnemiesPerWave + (room.currentWave - 1);
        for (int j = 0; j < count; j++) {
            spawnEnemySafely(room, random.nextBoolean() ? "melee" : "ranged");
        }
    }

    private void spawnEnemySafely(Room room, String type) {
        float margin = 60f;
        float ex = 0, ey = 0;
        boolean posValid = false;
        int attempts = 0;

        Rectangle tempBounds = new Rectangle(0, 0, 32, 32);
        while (!posValid && attempts < 15) {
            ex = room.bounds.x + margin + random.nextFloat() * (room.bounds.width - margin * 2);
            ey = room.bounds.y + margin + random.nextFloat() * (room.bounds.height - margin * 2);

            tempBounds.setPosition(ex, ey);
            if (!isColliding(tempBounds)) {
                posValid = true;
            }
            attempts++;
        }

        Enemy e = new Enemy(ex, ey, type);
        applyDifficultyToEnemy(e);
        room.addEnemy(e);
    }

    private void applyDifficultyToEnemy(Enemy enemy) {
        if (enemy == null || gameSettings == null) return;

        float scaledX = currentLevel * 0.5f;
        float baseDifficulty = gameSettings.getHpMultiplier() * 15f;
        enemy.hp = (float)Math.pow(3, scaledX) + (2f * baseDifficulty);

        float speedMult = gameSettings.getSpeedMultiplier();
        if (currentLevel >= 4) {
            speedMult *= 1f + (currentLevel - 3) * 0.15f;
        }
        enemy.speed = enemy.speed * speedMult;
    }

    private void clearAllEffects() {
        for (CoinEffectView e : coinEffects) e.dispose();
        for (DamageTextView e : damageTexts) e.dispose();
        for (ExplosionEffect e : explosions) e.dispose();
        for (HealTextView e : healTexts) e.dispose();
        coinEffects.clear();
        damageTexts.clear();
        explosions.clear();
        healTexts.clear();
    }

    private void restartGame() {
        playerX = 150f;
        playerY = 300f;
        playerMoney = initialMoney;
        attackVisualTimer = 0f;
        isGameOverScreen = false;
        isGameClearScreen = false;
        isInRoom = false;
        roomLocked = false;
        currentRoom = null;
        currentLevel = 1;
        inflationTimer = 0f;
        bullets.clear();
        initializeRoomsAndEntities();
        AudioManager.playLevelMusic(currentLevel);
    }

    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        if (hitSoundCooldown > 0) hitSoundCooldown -= delta;

        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            gameSettings.cycleDifficulty();
            for (Enemy e : getAllEnemies()) {
                applyDifficultyToEnemy(e);
            }
        }

        if (isGameOverScreen) {
            gameOverTimer += delta;
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) restartGame();
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) Gdx.app.exit();
            drawScene();
            drawGameOverUI();
            return;
        }

        if (isGameClearScreen) {
            gameClearTimer += delta;
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) restartGame();
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) Gdx.app.exit();
            drawScene();
            drawGameClearUI();
            return;
        }

        camTime += delta;
        if (attackVisualTimer > 0) attackVisualTimer -= delta;
        if (moneyShakeTimer > 0) moneyShakeTimer -= delta;

        if (currentLevel == 3) {
            inflationTimer += delta;
            if (inflationTimer >= 2f) {
                playerMoney = Math.max(0, playerMoney - 1);
                inflationTimer = 0f;
                moneyShakeAmount = 3f;
                moneyShakeTimer = 0.1f;
            }
        }

        if (playerMoney <= 0) {
            if (!isGameOverScreen) {
                AudioManager.playGameOver();
            }
            isGameOverScreen = true;
            gameOverTimer = 0f;
            return;
        }

        updateCurrentRoom();

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) currentWeapon = availableWeapons.get(0);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) currentWeapon = availableWeapons.get(1);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) currentWeapon = availableWeapons.get(2);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) currentWeapon = availableWeapons.get(3);

        float moveX = 0f;
        float moveY = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) moveY += 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) moveY -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) moveX -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) moveX += 1f;

        if (moveX != 0 || moveY != 0) {
            lastMoveX = moveX;
            lastMoveY = moveY;
        }

        if (moveX != 0f || moveY != 0f) {
            float length = (float) Math.sqrt(moveX * moveX + moveY * moveY);
            float dx = (moveX / length) * PLAYER_SPEED * delta;
            float dy = (moveY / length) * PLAYER_SPEED * delta;

            nextPlayerBounds.set(playerX + dx, playerY, PLAYER_WIDTH, PLAYER_HEIGHT);
            if (!isColliding(nextPlayerBounds)) {
                playerX += dx;
            }
            nextPlayerBounds.set(playerX, playerY + dy, PLAYER_WIDTH, PLAYER_HEIGHT);
            if (!isColliding(nextPlayerBounds)) {
                playerY += dy;
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            interactWithDoors();
            tryEnterPortal();
        }

        currentWeapon.update(delta);
        if ((Gdx.input.isButtonPressed(Input.Buttons.LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT)) && currentWeapon.canShoot()) {
            fireWeapon(delta);
        }

        Rectangle playerRect = new Rectangle(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT);
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.update(delta);

            if (!bullet.isAlive()) {
                bullets.remove(i);
                continue;
            }

            if (isColliding(bullet.getBounds())) {
                bullets.remove(i);
                explosions.add(new ExplosionEffect(bullet.x, bullet.y));
                continue;
            }

            if (bullet.isEnemy) {
                if (bullet.getBounds().overlaps(playerRect)) {
                    playerMoney = Math.max(0, (int)(playerMoney - bullet.damage));
                    moneyShakeAmount = 3f;
                    moneyShakeTimer = 0.1f;
                    damageTexts.add(new DamageTextView(playerX, playerY + 30, "-" + (int)bullet.damage + " $"));

                    if (hitSoundCooldown <= 0f) {
                        AudioManager.playHit();
                        hitSoundCooldown = 0.4f;
                    }

                    bullets.remove(i);
                }
            } else if (currentRoom != null) {
                boolean hit = false;
                for (int j = currentRoom.enemies.size() - 1; j >= 0; j--) {
                    Enemy enemy = currentRoom.enemies.get(j);
                    if (bullet.getBounds().overlaps(enemy.getBounds())) {
                        enemy.hp -= bullet.damage;
                        explosions.add(new ExplosionEffect(enemy.x, enemy.y));
                        damageTexts.add(new DamageTextView(enemy.x, enemy.y + 30, "-" + (int)bullet.damage + " HP"));
                        if (enemy.hp <= 0) {
                            currentRoom.removeEnemy(enemy);

                            float dropChance = random.nextFloat();
                            if (dropChance < 0.15f) {
                                lootDrops.add(new LootDrop(enemy.x, enemy.y, "coin_large"));
                            } else if (dropChance < 0.45f) {
                                lootDrops.add(new LootDrop(enemy.x, enemy.y, "coin_medium"));
                            } else {
                                lootDrops.add(new LootDrop(enemy.x, enemy.y, "coin_small"));
                            }
                        }
                        hit = true;
                        break;
                    }
                }
                if (hit) bullets.remove(i);
            }
        }

        for (Coin coin : coins) {
            if (!coin.isCollected && playerRect.overlaps(coin.getBounds())) {
                coin.isCollected = true;
                playerMoney += 20;
                moneyShakeAmount = 2f;
                moneyShakeTimer = 0.1f;

                for (int j = 0; j < 6; j++) {
                    coinEffects.add(new CoinEffectView(coin.x, coin.y));
                }
            }
        }

        for (int i = lootDrops.size() - 1; i >= 0; i--) {
            LootDrop loot = lootDrops.get(i);
            if (!loot.collected && playerRect.overlaps(loot.getBounds())) {
                loot.collected = true;

                int reward = 0;
                float shake = 1f;
                int effectCount = 2;

                if (loot.type.equals("coin_small")) {
                    reward = 10; shake = 1.0f; effectCount = 2;
                } else if (loot.type.equals("coin_medium")) {
                    reward = 25; shake = 2.0f; effectCount = 4;
                } else if (loot.type.equals("coin_large")) {
                    reward = 50; shake = 3.5f; effectCount = 8;
                }

                playerMoney += reward;
                moneyShakeAmount = shake;
                moneyShakeTimer = 0.15f;
                AudioManager.playCoin();

                for (int j = 0; j < effectCount; j++) {
                    coinEffects.add(new CoinEffectView(loot.x, loot.y));
                }

                lootDrops.remove(i);
            }
        }

        if (currentRoom != null) {
            if (currentRoom.waveAnnouncementTimer > 0) {
                currentRoom.waveAnnouncementTimer -= delta;
            }

            for (int i = currentRoom.enemies.size() - 1; i >= 0; i--) {
                Enemy enemy = currentRoom.enemies.get(i);
                float oldX = enemy.x;
                float oldY = enemy.y;

                enemy.updateInRoom(delta, playerX, playerY, currentRoom.bounds, currentRoom.enemies);
                if (isColliding(enemy.getBounds())) {
                    enemy.x = oldX;
                    enemy.y = oldY;
                }

                if (playerRect.overlaps(enemy.getBounds())) {
                    float damage = 15f * delta;
                    playerMoney = Math.max(0, (int)(playerMoney - damage));
                    moneyShakeAmount = 2f;
                    moneyShakeTimer = 0.05f;

                    if (hitSoundCooldown <= 0f) {
                        AudioManager.playHit();
                        hitSoundCooldown = 0.4f;
                    }
                }

                if (enemy.type.equals("ranged") && enemy.fireTimer >= enemy.fireCooldown) {
                    enemy.fireTimer = 0f;
                    float ex = enemy.x + enemy.width / 2f;
                    float ey = enemy.y + enemy.height / 2f;
                    float px = playerX + PLAYER_WIDTH / 2f;
                    float py = playerY + PLAYER_HEIGHT / 2f;
                    float angle = (float) Math.toDegrees(Math.atan2(py - ey, px - ex));
                    bullets.add(new Bullet(ex, ey, angle, 250f, 25f, "enemy_laser", true));
                }
            }

            if (roomLocked && currentRoom.allEnemiesDefeated()) {
                if (currentRoom.currentWave < currentRoom.maxWaves) {
                    if (!currentRoom.isWaitingForWave) {
                        currentRoom.isWaitingForWave = true;
                        currentRoom.waveDelayTimer = 3.0f;
                    } else {
                        currentRoom.waveDelayTimer -= delta;
                        if (currentRoom.waveDelayTimer <= 0) {
                            currentRoom.isWaitingForWave = false;
                            currentRoom.currentWave++;
                            spawnWave(currentRoom);
                            currentRoom.waveAnnouncementTimer = 2.0f;
                        }
                    }
                } else {
                    roomLocked = false;
                    currentRoom.clear();
                    bullets.clear();
                    Rectangle expandedRoom = new Rectangle(currentRoom.bounds.x - 20, currentRoom.bounds.y - 20, currentRoom.bounds.width + 40, currentRoom.bounds.height + 40);
                    for (DoorView door : roomView.getDoors()) {
                        if (expandedRoom.overlaps(door.getBounds())) {
                            door.setOpen(true);
                        }
                    }
                }
            }
        }

        for (int i = coinEffects.size() - 1; i >= 0; i--) {
            CoinEffectView e = coinEffects.get(i);
            e.update(delta);
            if (!e.isActive()) { e.dispose(); coinEffects.remove(i); }
        }
        for (int i = damageTexts.size() - 1; i >= 0; i--) {
            DamageTextView e = damageTexts.get(i);
            e.update(delta);
            if (!e.isActive()) { e.dispose(); damageTexts.remove(i); }
        }
        for (int i = explosions.size() - 1; i >= 0; i--) {
            ExplosionEffect e = explosions.get(i);
            e.update(delta);
            if (!e.isActive()) { e.dispose(); explosions.remove(i); }
        }
        for (int i = healTexts.size() - 1; i >= 0; i--) {
            HealTextView e = healTexts.get(i);
            e.update(delta);
            if (!e.isActive()) { e.dispose(); healTexts.remove(i); }
        }

        camera.position.set(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT / 2f, 0);
        camera.update();

        drawScene();
        drawUI();
    }

    private void updateCurrentRoom() {
        Room previousRoom = currentRoom;
        currentRoom = null;

        for (Room room : rooms) {
            float checkX = playerX + PLAYER_WIDTH / 2f;
            float checkY = playerY + PLAYER_HEIGHT / 2f;
            if (room.playerIsInRoom(checkX, checkY, 1f, 1f)) {
                currentRoom = room;
                break;
            }
        }

        if (currentRoom != previousRoom && currentRoom != null && !currentRoom.isCleared) {
            if (!currentRoom.isEntered) {
                currentRoom.enter();
                float directionX = (currentRoom.bounds.x + currentRoom.bounds.width / 2f) - (playerX + PLAYER_WIDTH / 2f);
                float directionY = (currentRoom.bounds.y + currentRoom.bounds.height / 2f) - (playerY + PLAYER_HEIGHT / 2f);
                float length = (float) Math.sqrt(directionX * directionX + directionY * directionY);
                if (length > 0) {
                    playerX += (directionX / length) * 35f;
                    playerY += (directionY / length) * 35f;
                }

                if (!currentRoom.enemies.isEmpty()) {
                    roomLocked = true;
                    lockedRoomBounds = currentRoom.bounds;

                    if (currentRoom.maxWaves > 1) {
                        currentRoom.waveAnnouncementTimer = 2.0f;
                    }

                    Rectangle expandedRoom = new Rectangle(currentRoom.bounds.x - 20, currentRoom.bounds.y - 20, currentRoom.bounds.width + 40, currentRoom.bounds.height + 40);
                    for (DoorView door : roomView.getDoors()) {
                        if (expandedRoom.overlaps(door.getBounds())) {
                            door.setOpen(false);
                        }
                    }
                }
            }
        }

        if (currentRoom == null) {
            roomLocked = false;
        }
    }

    private void fireWeapon(float delta) {
        if (playerMoney < currentWeapon.costPerShot) {
            return;
        }

        currentWeapon.shoot();
        AudioManager.playShoot(currentWeapon.type);

        playerMoney -= currentWeapon.costPerShot;
        moneyShakeAmount = GameConfig.MONEY_SHAKE_AMOUNT;
        moneyShakeTimer = 0.1f;
        Enemy target = null;
        if (currentRoom != null && currentRoom.enemies.size() > 0) {
            float nearestDist = Float.MAX_VALUE;
            for (Enemy enemy : currentRoom.enemies) {
                float dx = enemy.x - playerX;
                float dy = enemy.y - playerY;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist < nearestDist) {
                    nearestDist = dist;
                    target = enemy;
                }
            }
        }

        float baseAngle = 0f;
        if (target != null) {
            float targetCenterX = target.x + target.width / 2f;
            float targetCenterY = target.y + target.height / 2f;
            float dx = targetCenterX - (playerX + PLAYER_WIDTH / 2f);
            float dy = targetCenterY - (playerY + PLAYER_HEIGHT / 2f);
            float angleToTarget = (float) Math.atan2(dy, dx);
            baseAngle = (float) Math.toDegrees(angleToTarget);
        } else {
            baseAngle = (float) Math.toDegrees(Math.atan2(lastMoveY, lastMoveX));
        }

        for (int i = 0; i < currentWeapon.bulletsPerShot; i++) {
            float spread = (random.nextFloat() - 0.5f) * currentWeapon.spread;
            float finalAngle = baseAngle + spread;
            bullets.add(new Bullet(
                playerX + PLAYER_WIDTH / 2f,
                playerY + PLAYER_HEIGHT / 2f,
                finalAngle,
                currentWeapon.bulletSpeed,
                currentWeapon.damage,
                currentWeapon.type,
                false
            ));
        }

        attackVisualTimer = 0.1f;
    }

    private void drawScene() {
        batch.setProjectionMatrix(camera.combined);
        roomView.render(batch, camTime);

        globalShapeRenderer.setProjectionMatrix(camera.combined);

        globalShapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Coin coin : coins) coin.render(globalShapeRenderer);
        for (HealthPack pack : healthPacks) pack.render(globalShapeRenderer);
        for (LootDrop loot : lootDrops) loot.render(globalShapeRenderer);

        for (Room room : rooms) {
            if (room.isEmptyZenRoom) {
                for (Vector2 tree : room.trees) {
                    drawPineTree(globalShapeRenderer, tree.x, tree.y);
                }
            }

            for (Enemy enemy : room.enemies) {
                enemyView.render(globalShapeRenderer, enemy.x, enemy.y, enemy.type, camTime);
            }
            if (room.isCleared && room.isExitPortal) {
                draw3DPortal(room.portalBounds.x, room.portalBounds.y, camTime);
            }
        }

        if (attackVisualTimer > 0) {
            globalShapeRenderer.setColor(1, 1, 1, 0.35f);
            globalShapeRenderer.circle(playerX + PLAYER_WIDTH / 2f, playerY + PLAYER_HEIGHT / 2f, 55f);
        }
        globalShapeRenderer.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        globalShapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        globalShapeRenderer.setColor(0, 0, 0, 0.7f);
        for (Room room : rooms) {
            if (!room.isEntered && room != currentRoom) {
                globalShapeRenderer.rect(room.bounds.x, room.bounds.y, room.bounds.width, room.bounds.height);
            }
        }
        globalShapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        globalShapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (Bullet bullet : bullets) {
            bullet.render(globalShapeRenderer);
        }
        globalShapeRenderer.end();

        for (CoinEffectView e : coinEffects) e.render(batch);
        for (ExplosionEffect e : explosions) e.render(batch);

        float targetEnemyX = 0;
        float targetEnemyY = 0;
        if (currentRoom != null && currentRoom.enemies.size() > 0) {
            Enemy nearest = currentRoom.enemies.get(0);
            float minDist = Float.MAX_VALUE;
            for (Enemy enemy : currentRoom.enemies) {
                float dx = enemy.x - playerX;
                float dy = enemy.y - playerY;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist < minDist) {
                    minDist = dist;
                    nearest = enemy;
                }
            }
            targetEnemyX = nearest.x + nearest.width / 2;
            targetEnemyY = nearest.y + nearest.height / 2;
        }
        playerView.render(batch, playerX, playerY, camTime * 40f, targetEnemyX, targetEnemyY, lastMoveX, lastMoveY);

        for (DamageTextView e : damageTexts) e.render(batch);
        for (HealTextView e : healTexts) e.render(batch);
    }

    private void drawPineTree(ShapeRenderer sr, float x, float y) {
        sr.setColor(0f, 0f, 0f, 0.35f);
        sr.ellipse(x - 15, y - 4, 40, 12);
        sr.setColor(0.22f, 0.1f, 0.02f, 1f);
        sr.rect(x - 4, y, 14, 14);
        sr.setColor(0.08f, 0.32f, 0.25f, 1f);
        sr.triangle(x - 24, y + 12, x, y + 12, x, y + 38);
        sr.setColor(0.14f, 0.48f, 0.38f, 1f);
        sr.triangle(x, y + 12, x + 24, y + 12, x, y + 38);
        sr.setColor(0.11f, 0.4f, 0.32f, 1f);
        sr.triangle(x - 18, y + 28, x, y + 28, x, y + 54);
        sr.setColor(0.18f, 0.58f, 0.46f, 1f);
        sr.triangle(x, y + 28, x + 18, y + 28, x, y + 54);
    }

    public void draw3DPortal(float x, float y, float time) {
        globalShapeRenderer.setColor(0, 0, 0, 0.4f);
        globalShapeRenderer.ellipse(x - 20, y - 8, 90, 20);
        float pulse = (float) Math.sin(time * 5f) * 4f;
        globalShapeRenderer.setColor(0.3f, 0f, 0.6f, 0.4f);
        globalShapeRenderer.ellipse(x + 10, y, 30 + pulse, 75);
        globalShapeRenderer.setColor(0.1f, 0.6f, 1f, 0.7f);
        globalShapeRenderer.ellipse(x + 17, y + 10, 16 - pulse, 55);
        globalShapeRenderer.setColor(0.2f, 0.2f, 0.25f, 1f);
        globalShapeRenderer.rect(x - 10, y, 16, 80);
        globalShapeRenderer.setColor(0.35f, 0.35f, 0.4f, 1f);
        globalShapeRenderer.rect(x - 10, y + 80, 16, 6);
        globalShapeRenderer.rect(x + 44, y, 16, 80);
        globalShapeRenderer.rect(x + 44, y + 80, 16, 6);
        globalShapeRenderer.setColor(0.25f, 0.25f, 0.3f, 1f);
        globalShapeRenderer.rect(x - 14, y + 70, 78, 12);
    }

    private void drawUI() {
        batch.setProjectionMatrix(uiMatrix);
        batch.begin();

        if (currentRoom != null) {
            if (currentRoom.waveAnnouncementTimer > 0) {
                float alpha = Math.min(1f, currentRoom.waveAnnouncementTimer);
                gameOverFont.setColor(new Color(1f, 0.2f, 0.2f, alpha));
                gameOverFont.getData().setScale(3.5f);
                gameOverFont.draw(batch, "WAVE " + currentRoom.currentWave + " / " + currentRoom.maxWaves, 450, 480);
            } else if (currentRoom.isWaitingForWave) {
                gameOverFont.setColor(Color.YELLOW);
                gameOverFont.getData().setScale(2f);
                int secondsLeft = (int) Math.ceil(currentRoom.waveDelayTimer);
                gameOverFont.draw(batch, "NEXT WAVE IN: " + secondsLeft + "s", 460, 480);
            }
        }

        if (playerMoney < 50) {
            float pulse = (float) Math.abs(Math.sin(camTime * 8f));
            gameOverFont.setColor(new Color(1f, 0.1f, 0.1f, 0.6f + 0.4f * pulse));
            gameOverFont.getData().setScale(2.0f);
            gameOverFont.draw(batch, "CRITICAL FUNDS: ALMOST BANKRUPT!", 350, 600);
        } else if (playerMoney < 100) {
            float pulse = (float) Math.abs(Math.sin(camTime * 3f));
            gameOverFont.setColor(new Color(1f, 0.6f, 0f, 0.7f + 0.3f * pulse));
            gameOverFont.getData().setScale(1.5f);
            gameOverFont.draw(batch, "WARNING: LOW BALANCE", 420, 600);
        }

        gameOverFont.getData().setScale(3f);
        gameOverFont.setColor(1f, 0.84f, 0f, 1f);

        float shakeX = 0, shakeY = 0;
        if (moneyShakeTimer > 0) {
            shakeX = (random.nextFloat() - 0.5f) * moneyShakeAmount;
            shakeY = (random.nextFloat() - 0.5f) * moneyShakeAmount;
        }

        gameOverFont.draw(batch, "$ " + playerMoney, 50 + shakeX, 680 + shakeY);
        gameOverFont.getData().setScale(1.5f);
        gameOverFont.setColor(Color.WHITE);

        String levelName = getLevelName(currentLevel);
        gameOverFont.draw(batch, "Level " + currentLevel + ": " + levelName, 50, 630);

        gameOverFont.getData().setScale(1.2f);
        gameOverFont.setColor(Color.CYAN);
        gameOverFont.draw(batch, "1-4: " + currentWeapon.name + " ($" + currentWeapon.costPerShot + "/shot)", 50, 580);

        gameOverFont.setColor(Color.YELLOW);
        if (currentRoom != null) {
            if (currentRoom.isEmptyZenRoom) {
                gameOverFont.draw(batch, "Zen Room", 50, 530);
            } else {
                if (currentRoom.maxWaves > 1) {
                    gameOverFont.draw(batch, "Wave " + currentRoom.currentWave + "/" + currentRoom.maxWaves + " | Enemies: " + currentRoom.enemies.size(), 50, 530);
                } else {
                    gameOverFont.draw(batch, "Enemies: " + currentRoom.enemies.size(), 50, 530);
                }
            }
        } else {
            gameOverFont.draw(batch, "Not in room", 50, 530);
        }

        if (currentRoom != null && roomLocked && !currentRoom.isWaitingForWave) {
            gameOverFont.setColor(Color.RED);
            gameOverFont.getData().setScale(2f);
            gameOverFont.draw(batch, "KILL ALL ENEMIES!", 300, 680);
        }
        if (currentRoom != null && currentRoom.isCleared && currentRoom.isExitPortal) {
            gameOverFont.setColor(Color.GREEN);
            gameOverFont.getData().setScale(2f);
            gameOverFont.draw(batch, "EXIT PORTAL OPEN!", 300, 680);
        }

        if (currentLevel == 3) {
            gameOverFont.setColor(Color.RED);
            gameOverFont.getData().setScale(1.5f);
            gameOverFont.draw(batch, "INFLATION: -$1 every 2 sec", 50, 480);
        }

        gameOverFont.setColor(Color.WHITE);
        gameOverFont.getData().setScale(1.2f);
        gameOverFont.draw(batch, "Difficulty: " + gameSettings.getDifficulty().name(), 50, 440);

        batch.end();

        try {
            minimapUI.render(batch, playerX, playerY, coins, getAllEnemies(), rooms);
        } catch (Throwable t) {
            // safe-ignore
        }
    }

    private List<Enemy> getAllEnemies() {
        List<Enemy> allEnemies = new ArrayList<>();
        for (Room room : rooms) {
            allEnemies.addAll(room.enemies);
        }
        return allEnemies;
    }
    // ---------------------------------------------

    private void drawGameOverUI() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        globalShapeRenderer.setProjectionMatrix(uiMatrix);
        globalShapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        globalShapeRenderer.setColor(0, 0, 0, 0.8f);
        globalShapeRenderer.rect(0, 0, 1280, 720);
        globalShapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(uiMatrix);

        batch.begin();
        gameOverFont.setColor(Color.RED);
        gameOverFont.getData().setScale(3f);
        gameOverFont.draw(batch, "BANKRUPTCY!", 420, 450);

        gameOverFont.setColor(Color.YELLOW);
        gameOverFont.getData().setScale(2f);
        gameOverFont.draw(batch, "Balance: $" + playerMoney, 420, 350);

        gameOverFont.setColor(Color.WHITE);
        gameOverFont.getData().setScale(1.5f);
        gameOverFont.draw(batch, "Level " + currentLevel + " - " + getLevelName(currentLevel), 420, 280);

        gameOverFont.getData().setScale(1.5f);
        gameOverFont.draw(batch, "Press [R] to Restart | [ESC] to Exit", 360, 150);
        batch.end();
    }

    private void drawGameClearUI() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        globalShapeRenderer.setProjectionMatrix(uiMatrix);
        globalShapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        globalShapeRenderer.setColor(0, 0, 0, 0.85f);
        globalShapeRenderer.rect(0, 0, 1280, 720);
        globalShapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(uiMatrix);

        batch.begin();
        gameOverFont.setColor(Color.GREEN);
        gameOverFont.getData().setScale(3.5f);
        gameOverFont.draw(batch, "YOU SURVIVED!", 400, 500);

        gameOverFont.setColor(Color.GOLD);
        gameOverFont.getData().setScale(2f);
        gameOverFont.draw(batch, "Final Balance: $" + playerMoney, 450, 380);

        gameOverFont.setColor(Color.WHITE);
        gameOverFont.getData().setScale(1.5f);
        gameOverFont.draw(batch, "You successfully escaped the dungeon.", 380, 280);

        gameOverFont.getData().setScale(1.5f);
        gameOverFont.draw(batch, "Press [R] to Play Again | [ESC] to Exit", 360, 180);
        batch.end();
    }

    private boolean isColliding(Rectangle bounds) {
        for (WallView wall : roomView.getWalls()) {
            if (bounds.overlaps(wall.getBounds())) return true;
        }
        for (DoorView door : roomView.getDoors()) {
            if (!door.isOpen() && bounds.overlaps(door.getBounds())) return true;
        }

        if (roomLocked && currentRoom != null) {
            Rectangle rb = currentRoom.bounds;
            if (bounds.x < rb.x ||
                bounds.x + bounds.width > rb.x + rb.width ||
                bounds.y < rb.y ||
                bounds.y + bounds.height > rb.y + rb.height) {

                return true;
            }
        }

        return false;
    }

    private void interactWithDoors() {
        if (roomLocked) {
            return;
        }

        Rectangle interactionArea = new Rectangle(
            playerX - 20,
            playerY - 20,
            PLAYER_WIDTH + 40,
            PLAYER_HEIGHT + 40
        );
        for (DoorView door : roomView.getDoors()) {
            if (interactionArea.overlaps(door.getBounds())) {
                door.setOpen(!door.isOpen());
                break;
            }
        }
    }

    private void tryEnterPortal() {
        if (currentRoom == null) return;
        if (!currentRoom.isCleared) return;
        if (!currentRoom.isExitPortal) return;

        Rectangle playerRect = new Rectangle(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT);
        if (playerRect.overlaps(currentRoom.portalBounds)) {
            AudioManager.playPortal();
            goToNextLevel();
        }
    }

    private void goToNextLevel() {
        currentLevel++;
        if (currentLevel > 7) {
            isGameClearScreen = true;
            gameClearTimer = 0f;
            AudioManager.playVictory();
            return;
        }

        int portalTax = (int)(playerMoney * 0.20f);
        playerMoney -= portalTax;

        playerX = 150f;
        playerY = 300f;
        bullets.clear();
        initializeRoomsAndEntities();
        AudioManager.playLevelMusic(currentLevel);
    }

    public void dispose() {
        batch.dispose();
        globalShapeRenderer.dispose();
        gameOverFont.dispose();
        roomView.dispose();
        playerView.dispose();
        hud.dispose();
        minimapUI.dispose();
        weaponPanel.dispose();
        upgradeUI.dispose();
        slotMachineUI.dispose();

        clearAllEffects();
        bullets.clear();
    }

    private String getLevelName(int level) {
        switch (level) {
            case 1: return "Slums";
            case 2: return "Casino";
            case 3: return "Wall-Street";
            case 4: return "Business-Center";
            case 5: return "Financial-Abyss";
            case 6: return "Crypto-Maze";
            case 7: return "Space-Station";
            default: return "Unknown";
        }
    }
}
