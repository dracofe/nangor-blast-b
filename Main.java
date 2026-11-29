package game;

/** Demo singkat: map 5x5 dengan satu block, untuk mencoba perilaku Player. */
public class Main {
    public static void main(String[] args) throws InterruptedException {
        Thread.currentThread().setName("main-game");

        GameWorld world = new GameWorld() {
            public boolean isInBounds(Position p) { return p.x() >= 0 && p.y() >= 0 && p.x() < 5 && p.y() < 5; }
            public boolean isWalkable(Position p) { return isInBounds(p) && !(p.x() == 2 && p.y() == 1); }
        };

        Player player = new Player(world, new Position(1, 1));
        player.setOnLose(() -> System.out.println(">>> GAME OVER: LOSE"));

        System.out.println("D -> " + player.moveByKey('D')); // terhalang block (2,1)
        System.out.println("S -> " + player.moveByKey('S')); // TOO_FAST atau MOVED
        Thread.sleep(300);
        System.out.println("S -> " + player.moveByKey('S'));
        System.out.println("Posisi: " + player.getPosition());

        Object ledakan1 = new Object();
        player.takeDamage(ledakan1, "Explosion");       // nyawa 3 -> 2, respawn + invulnerable
        player.takeDamage(new Object(), "Enemy");       // diabaikan (invulnerable)
        Thread.sleep(1600);                              // invulnerable habis
        player.takeDamage(ledakan1, "Explosion");       // diabaikan (aktivasi sama)
        player.endDamageSource(ledakan1);
        player.takeDamage(new Object(), "Enemy");       // nyawa 2 -> 1
        Thread.sleep(1600);
        player.takeDamage(new Object(), "Hazard");      // nyawa 1 -> 0 => LOSE
    }
}
