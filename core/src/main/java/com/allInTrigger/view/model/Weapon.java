package com.allInTrigger.view.model;

public class Weapon {
    public String name;
    public String type;
    public float fireRate;
    public float bulletSpeed;
    public float spread;
    public int bulletsPerShot;
    public float damage;
    public int costPerShot;
    public float timeSinceLastShot = 0;

    public Weapon(String name, String type, float fireRate, float bulletSpeed, float spread, int bulletsPerShot, float damage, int costPerShot) {
        this.name = name;
        this.type = type;
        this.fireRate = fireRate;
        this.bulletSpeed = bulletSpeed;
        this.spread = spread;
        this.bulletsPerShot = bulletsPerShot;
        this.damage = damage;
        this.costPerShot = costPerShot; // Gamble Knight economy
    }

    public void update(float delta) {
        timeSinceLastShot += delta;
    }

    public boolean canShoot() {
        return timeSinceLastShot >= fireRate;
    }

    public void shoot() {
        timeSinceLastShot = 0;
    }

    // БАЛАНС 2.0:
    public static Weapon createPistol() {
        return new Weapon("Pistol", "pistol", 0.35f, 650f, 3f, 1, 15f, 2);
    }

    public static Weapon createShotgun() {
        return new Weapon("Shotgun", "shotgun", 0.65f, 450f, 25f, 7, 10f, 18);
    }

    public static Weapon createRifle() {
        return new Weapon("Rifle", "rifle", 0.15f, 900f, 1.5f, 1, 25f, 8);
    }

    public static Weapon createMinigun() {
        return new Weapon("Minigun", "minigun", 0.06f, 700f, 16f, 1, 8f, 4);
    }
}
