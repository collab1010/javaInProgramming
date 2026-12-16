import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferStrategy;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.zip.CRC32;

public final class StaffEngineShowcase {

    public static final class InputCodec {
        public static final int BIT_UP = 1;
        public static final int BIT_DOWN = 1 << 1;
        public static final int BIT_LEFT = 1 << 2;
        public static final int BIT_RIGHT = 1 << 3;
        public static final int BIT_FIRE = 1 << 4;
        public static final int BIT_DASH = 1 << 5;

        public static int pack(int flags, int aimX, int aimY) {
            int clampedX = Math.max(0, Math.min(4095, aimX));
            int clampedY = Math.max(0, Math.min(4095, aimY));
            return (flags & 0xFF) | ((clampedX & 0xFFF) << 8) | ((clampedY & 0xFFF) << 20);
        }

        public static int unpackFlags(int packed) { return packed & 0xFF; }
        public static int unpackAimX(int packed) { return (packed >>> 8) & 0xFFF; }
        public static int unpackAimY(int packed) { return (packed >>> 20) & 0xFFF; }
    }

    public static final class SpatialGrid {
        private final int cols;
        private final int rows;
        private final double invCellSize;
        private final int[] cellHeads;
        private final int[] nextEntity;

        public SpatialGrid(int worldWidth, int worldHeight, int cellSize, int maxEntities) {
            this.cols = (worldWidth + cellSize - 1) / cellSize;
            this.rows = (worldHeight + cellSize - 1) / cellSize;
            this.invCellSize = 1.0 / cellSize;
            this.cellHeads = new int[cols * rows];
            this.nextEntity = new int[maxEntities];
        }

        public void clear() {
            Arrays.fill(cellHeads, -1);
        }

        public void insert(int entityIdx, double x, double y) {
            int c = Math.max(0, Math.min(cols - 1, (int) (x * invCellSize)));
            int r = Math.max(0, Math.min(rows - 1, (int) (y * invCellSize)));
            int cell = r * cols + c;
            nextEntity[entityIdx] = cellHeads[cell];
            cellHeads[cell] = entityIdx;
        }

        public int getCols() { return cols; }
        public int getRows() { return rows; }
        public double getInvCellSize() { return invCellSize; }
        public int getHead(int cell) { return cellHeads[cell]; }
        public int getNext(int entityIdx) { return nextEntity[entityIdx]; }
    }

    public static final class DeterministicRng {
        private long state;

        public DeterministicRng(long seed) {
            reset(seed);
        }

        public void reset(long seed) {
            this.state = (seed == 0L) ? 0x9E3779B97F4A7C15L : seed;
        }

        public long nextLong() {
            long x = state;
            x ^= x >>> 12;
            x ^= x << 25;
            x ^= x >>> 27;
            state = x;
            return x * 0x2545F4914F6CDD1DL;
        }

        public double nextDouble() {
            return (nextLong() >>> 11) * 0x1.0p-53;
        }

        public int nextInt(int bound) {
            return (int) (((nextLong() >>> 1) % bound));
        }
    }

    public static final class SimulationWorld {
        public static final int WIDTH = 1100;
        public static final int HEIGHT = 700;
        public static final double FIXED_DT = 1.0 / 60.0;

        public static final int MAX_ENEMIES = 256;
        public static final int MAX_PROJECTILES = 512;
        public static final int MAX_PARTICLES = 512;
        public static final int MAX_REPLAY_TICKS = 60 * 300;

        public static final byte TYPE_CHASER = 0;
        public static final byte TYPE_DASHER = 1;
        public static final byte TYPE_TANK = 2;

        public final double[] enemyX = new double[MAX_ENEMIES];
        public final double[] enemyY = new double[MAX_ENEMIES];
        public final double[] enemyPrevX = new double[MAX_ENEMIES];
        public final double[] enemyPrevY = new double[MAX_ENEMIES];
        public final double[] enemyVx = new double[MAX_ENEMIES];
        public final double[] enemyVy = new double[MAX_ENEMIES];
        public final double[] enemyR = new double[MAX_ENEMIES];
        public final int[] enemyHp = new int[MAX_ENEMIES];
        public final byte[] enemyType = new byte[MAX_ENEMIES];
        public final boolean[] enemyActive = new boolean[MAX_ENEMIES];

        public final double[] projX = new double[MAX_PROJECTILES];
        public final double[] projY = new double[MAX_PROJECTILES];
        public final double[] projPrevX = new double[MAX_PROJECTILES];
        public final double[] projPrevY = new double[MAX_PROJECTILES];
        public final double[] projVx = new double[MAX_PROJECTILES];
        public final double[] projVy = new double[MAX_PROJECTILES];
        public final boolean[] projActive = new boolean[MAX_PROJECTILES];

        public final double[] partX = new double[MAX_PARTICLES];
        public final double[] partY = new double[MAX_PARTICLES];
        public final double[] partVx = new double[MAX_PARTICLES];
        public final double[] partVy = new double[MAX_PARTICLES];
        public final double[] partLife = new double[MAX_PARTICLES];
        public final int[] partColor = new int[MAX_PARTICLES];
        public final boolean[] partActive = new boolean[MAX_PARTICLES];

        public final SpatialGrid enemyGrid = new SpatialGrid(WIDTH, HEIGHT, 64, MAX_ENEMIES);

        private final int[] inputTape = new int[MAX_REPLAY_TICKS];
        private int recordedTicks = 0;
        private boolean replayMode = false;

        private final long initialSeed;
        private final DeterministicRng rng;
        public long tick = 0;
        public long stateHash = 0;

        public double playerX, playerY, playerPrevX, playerPrevY;
        public double playerVx, playerVy;
        public final double playerRadius = 14.0;
        public int playerHp = 100;
        public double fireCooldown = 0.0;
        public double dashCooldown = 0.0;
        public double dashTimer = 0.0;
        public double invulnTimer = 0.0;
        public double spawnTimer = 0.0;
        public int score = 0;
        public int combo = 1;
        public double comboTimer = 0.0;
        public int wave = 1;
        public boolean gameOver = false;

        public int activeEnemyCount = 0;
        public int activeProjCount = 0;
        public int broadphaseChecks = 0;
        public int bruteForceEquivalentChecks = 0;

        private final ByteBuffer snapshotBuffer = ByteBuffer.allocateDirect(16384);
        private final CRC32 crc32 = new CRC32();

        public SimulationWorld(long seed) {
            this.initialSeed = seed;
            this.rng = new DeterministicRng(seed);
            reset(false);
        }

        public void reset(boolean startReplay) {
            this.replayMode = startReplay && recordedTicks > 0;
            if (!this.replayMode) {
                this.recordedTicks = 0;
            }
            this.rng.reset(initialSeed);
            this.tick = 0;
            this.playerX = this.playerPrevX = WIDTH * 0.5;
            this.playerY = this.playerPrevY = HEIGHT * 0.5;
            this.playerVx = 0.0;
            this.playerVy = 0.0;
            this.playerHp = 100;
            this.fireCooldown = 0.0;
            this.dashCooldown = 0.0;
            this.dashTimer = 0.0;
            this.invulnTimer = 0.0;
            this.spawnTimer = 0.0;
            this.score = 0;
            this.combo = 1;
            this.comboTimer = 0.0;
            this.wave = 1;
            this.gameOver = false;
            Arrays.fill(enemyActive, false);
            Arrays.fill(projActive, false);
            Arrays.fill(partActive, false);
            computeStateHash();
        }

        public boolean isReplayMode() { return replayMode; }
        public int getRecordedTicks() { return recordedTicks; }

        public void step(int livePackedInput) {
            if (gameOver && !replayMode) {
                return;
            }
            int packedInput;
            if (replayMode) {
                if (tick >= recordedTicks) {
                    replayMode = false;
                    return;
                }
                packedInput = inputTape[(int) tick];
            } else {
                packedInput = livePackedInput;
                if (tick < MAX_REPLAY_TICKS) {
                    inputTape[(int) tick] = packedInput;
                    recordedTicks = (int) tick + 1;
                }
            }
            playerPrevX = playerX;
            playerPrevY = playerY;
            for (int i = 0; i < MAX_ENEMIES; i++) {
                if (enemyActive[i]) {
                    enemyPrevX[i] = enemyX[i];
                    enemyPrevY[i] = enemyY[i];
                }
            }
            for (int i = 0; i < MAX_PROJECTILES; i++) {
                if (projActive[i]) {
                    projPrevX[i] = projX[i];
                    projPrevY[i] = projY[i];
                }
            }
            int flags = InputCodec.unpackFlags(packedInput);
            double aimX = InputCodec.unpackAimX(packedInput);
            double aimY = InputCodec.unpackAimY(packedInput);
            wave = 1 + (score / 250);
            if (comboTimer > 0.0) {
                comboTimer -= FIXED_DT;
                if (comboTimer <= 0.0) combo = 1;
            }
            double moveX = 0.0;
            double moveY = 0.0;
            if ((flags & InputCodec.BIT_LEFT) != 0) moveX -= 1.0;
            if ((flags & InputCodec.BIT_RIGHT) != 0) moveX += 1.0;
            if ((flags & InputCodec.BIT_UP) != 0) moveY -= 1.0;
            if ((flags & InputCodec.BIT_DOWN) != 0) moveY += 1.0;
            if (moveX != 0.0 && moveY != 0.0) {
                double invSqrt2 = 0.7071067811865476;
                moveX *= invSqrt2;
                moveY *= invSqrt2;
            }
            dashCooldown = Math.max(0.0, dashCooldown - FIXED_DT);
            dashTimer = Math.max(0.0, dashTimer - FIXED_DT);
            invulnTimer = Math.max(0.0, invulnTimer - FIXED_DT);
            if ((flags & InputCodec.BIT_DASH) != 0 && dashCooldown <= 0.0 && (moveX != 0.0 || moveY != 0.0)) {
                dashTimer = 0.14;
                invulnTimer = 0.22;
                dashCooldown = 1.15;
                spawnBurst(playerX, playerY, 10, 0x58D68D);
            }
            double speed = (dashTimer > 0.0) ? 760.0 : 310.0;
            playerVx = moveX * speed;
            playerVy = moveY * speed;
            playerX = clamp(playerX + playerVx * FIXED_DT, playerRadius, WIDTH - playerRadius);
            playerY = clamp(playerY + playerVy * FIXED_DT, playerRadius, HEIGHT - playerRadius);
            fireCooldown = Math.max(0.0, fireCooldown - FIXED_DT);
            if ((flags & InputCodec.BIT_FIRE) != 0 && fireCooldown <= 0.0) {
                double dx = aimX - playerX;
                double dy = aimY - playerY;
                double len = Math.hypot(dx, dy);
                if (len > 0.001) {
                    double dirX = dx / len;
                    double dirY = dy / len;
                    if (wave >= 3) {
                        spawnProjectile(playerX, playerY, dirX * 680.0, dirY * 680.0);
                        spawnRotatedProjectile(playerX, playerY, dirX, dirY, 0.09, 660.0);
                        spawnRotatedProjectile(playerX, playerY, dirX, dirY, -0.09, 660.0);
                        fireCooldown = 0.13;
                    } else {
                        spawnProjectile(playerX, playerY, dirX * 680.0, dirY * 680.0);
                        fireCooldown = 0.11;
                    }
                }
            }
            spawnTimer -= FIXED_DT;
            double spawnInterval = Math.max(0.16, 0.85 - (wave - 1) * 0.06);
            if (spawnTimer <= 0.0) {
                spawnEnemy(wave);
                spawnTimer = spawnInterval;
            }
            updateProjectiles();
            updateEnemies();
            rebuildSpatialGrid();
            resolveCollisions();
            updateParticles();
            tick++;
            computeStateHash();
        }

        private void spawnRotatedProjectile(double x, double y, double dx, double dy, double angleRad, double speed) {
            double cos = Math.cos(angleRad);
            double sin = Math.sin(angleRad);
            double rx = dx * cos - dy * sin;
            double ry = dx * sin + dy * cos;
            spawnProjectile(x, y, rx * speed, ry * speed);
        }

        private void spawnProjectile(double x, double y, double vx, double vy) {
            for (int i = 0; i < MAX_PROJECTILES; i++) {
                if (!projActive[i]) {
                    projActive[i] = true;
                    projX[i] = projPrevX[i] = x;
                    projY[i] = projPrevY[i] = y;
                    projVx[i] = vx;
                    projVy[i] = vy;
                    return;
                }
            }
        }

        private void spawnEnemy(int currentWave) {
            for (int i = 0; i < MAX_ENEMIES; i++) {
                if (!enemyActive[i]) {
                    enemyActive[i] = true;
                    int roll = rng.nextInt(100);
                    if (currentWave >= 2 && roll < 22) {
                        enemyType[i] = TYPE_DASHER;
                        enemyR[i] = 11.0;
                        enemyHp[i] = 1;
                    } else if (currentWave >= 3 && roll < 38) {
                        enemyType[i] = TYPE_TANK;
                        enemyR[i] = 22.0;
                        enemyHp[i] = 4 + (currentWave / 3);
                    } else {
                        enemyType[i] = TYPE_CHASER;
                        enemyR[i] = 14.0;
                        enemyHp[i] = 1 + (currentWave / 5);
                    }
                    int edge = rng.nextInt(4);
                    double sx, sy;
                    if (edge == 0) { sx = rng.nextDouble() * WIDTH; sy = -enemyR[i]; }
                    else if (edge == 1) { sx = WIDTH + enemyR[i]; sy = rng.nextDouble() * HEIGHT; }
                    else if (edge == 2) { sx = rng.nextDouble() * WIDTH; sy = HEIGHT + enemyR[i]; }
                    else { sx = -enemyR[i]; sy = rng.nextDouble() * HEIGHT; }
                    enemyX[i] = enemyPrevX[i] = sx;
                    enemyY[i] = enemyPrevY[i] = sy;
                    return;
                }
            }
        }

        private void spawnBurst(double x, double y, int count, int rgb) {
            int spawned = 0;
            for (int i = 0; i < MAX_PARTICLES && spawned < count; i++) {
                if (!partActive[i]) {
                    partActive[i] = true;
                    partX[i] = x;
                    partY[i] = y;
                    double angle = rng.nextDouble() * Math.PI * 2.0;
                    double spd = 60.0 + rng.nextDouble() * 220.0;
                    partVx[i] = Math.cos(angle) * spd;
                    partVy[i] = Math.sin(angle) * spd;
                    partLife[i] = 0.25 + rng.nextDouble() * 0.25;
                    partColor[i] = rgb;
                    spawned++;
                }
            }
        }

        private void updateProjectiles() {
            activeProjCount = 0;
            for (int i = 0; i < MAX_PROJECTILES; i++) {
                if (!projActive[i]) continue;
                projX[i] += projVx[i] * FIXED_DT;
                projY[i] += projVy[i] * FIXED_DT;
                if (projX[i] < -24 || projX[i] > WIDTH + 24 || projY[i] < -24 || projY[i] > HEIGHT + 24) {
                    projActive[i] = false;
                } else {
                    activeProjCount++;
                }
            }
        }

        private void updateEnemies() {
            activeEnemyCount = 0;
            for (int i = 0; i < MAX_ENEMIES; i++) {
                if (!enemyActive[i]) continue;
                activeEnemyCount++;
                double dx = playerX - enemyX[i];
                double dy = playerY - enemyY[i];
                double len = Math.hypot(dx, dy);
                double baseSpeed = switch (enemyType[i]) {
                    case TYPE_DASHER -> 215.0 + wave * 10.0;
                    case TYPE_TANK -> 75.0 + wave * 5.0;
                    default -> 125.0 + wave * 9.0;
                };
                if (len > 0.001) {
                    enemyVx[i] = (dx / len) * baseSpeed;
                    enemyVy[i] = (dy / len) * baseSpeed;
                }
                enemyX[i] += enemyVx[i] * FIXED_DT;
                enemyY[i] += enemyVy[i] * FIXED_DT;
            }
        }

        private void rebuildSpatialGrid() {
            enemyGrid.clear();
            for (int i = 0; i < MAX_ENEMIES; i++) {
                if (enemyActive[i]) {
                    enemyGrid.insert(i, enemyX[i], enemyY[i]);
                }
            }
        }

        private void resolveCollisions() {
            broadphaseChecks = 0;
            bruteForceEquivalentChecks = activeEnemyCount * activeProjCount;
            int cols = enemyGrid.getCols();
            int rows = enemyGrid.getRows();
            double invCell = enemyGrid.getInvCellSize();
            for (int p = 0; p < MAX_PROJECTILES; p++) {
                if (!projActive[p]) continue;
                int centerC = Math.max(0, Math.min(cols - 1, (int) (projX[p] * invCell)));
                int centerR = Math.max(0, Math.min(rows - 1, (int) (projY[p] * invCell)));
                boolean hit = false;
                for (int r = Math.max(0, centerR - 1); r <= Math.min(rows - 1, centerR + 1) && !hit; r++) {
                    for (int c = Math.max(0, centerC - 1); c <= Math.min(cols - 1, centerC + 1) && !hit; c++) {
                        int e = enemyGrid.getHead(r * cols + c);
                        while (e != -1) {
                            broadphaseChecks++;
                            if (enemyActive[e]) {
                                double dx = enemyX[e] - projX[p];
                                double dy = enemyY[e] - projY[p];
                                double hitR = enemyR[e] + 4.5;
                                if (dx * dx + dy * dy <= hitR * hitR) {
                                    projActive[p] = false;
                                    enemyHp[e]--;
                                    spawnBurst(projX[p], projY[p], 4, 0x60D3FF);
                                    if (enemyHp[e] <= 0) {
                                        enemyActive[e] = false;
                                        int pts = (enemyType[e] == TYPE_TANK ? 30 : 10) * combo;
                                        score += pts;
                                        combo = Math.min(16, combo + 1);
                                        comboTimer = 2.5;
                                        spawnBurst(enemyX[e], enemyY[e], 12, 0xF4575E);
                                    }
                                    hit = true;
                                    break;
                                }
                            }
                            e = enemyGrid.getNext(e);
                        }
                    }
                }
            }
            if (invulnTimer <= 0.0) {
                for (int e = 0; e < MAX_ENEMIES; e++) {
                    if (!enemyActive[e]) continue;
                    double dx = enemyX[e] - playerX;
                    double dy = enemyY[e] - playerY;
                    double sumR = enemyR[e] + playerRadius;
                    if (dx * dx + dy * dy <= sumR * sumR) {
                        enemyActive[e] = false;
                        playerHp -= 25;
                        invulnTimer = 0.75;
                        combo = 1;
                        spawnBurst(playerX, playerY, 18, 0xFFAE42);
                        if (playerHp <= 0) {
                            playerHp = 0;
                            gameOver = true;
                            return;
                        }
                    }
                }
            }
        }

        private void updateParticles() {
            for (int i = 0; i < MAX_PARTICLES; i++) {
                if (!partActive[i]) continue;
                partX[i] += partVx[i] * FIXED_DT;
                partY[i] += partVy[i] * FIXED_DT;
                partVx[i] *= 0.94;
                partVy[i] *= 0.94;
                partLife[i] -= FIXED_DT;
                if (partLife[i] <= 0.0) {
                    partActive[i] = false;
                }
            }
        }

        private void computeStateHash() {
            long h = 0xCBF29CE484222325L;
            h = (h ^ Double.doubleToRawLongBits(playerX)) * 0x100000001B3L;
            h = (h ^ Double.doubleToRawLongBits(playerY)) * 0x100000001B3L;
            h = (h ^ score) * 0x100000001B3L;
            h = (h ^ activeEnemyCount) * 0x100000001B3L;
            this.stateHash = h;
        }

        public ByteBuffer serializeBinarySnapshot() {
            snapshotBuffer.clear();
            snapshotBuffer.putInt(0);
            snapshotBuffer.putLong(tick);
            snapshotBuffer.putLong(stateHash);
            snapshotBuffer.putFloat((float) playerX);
            snapshotBuffer.putFloat((float) playerY);
            snapshotBuffer.putShort((short) playerHp);
            snapshotBuffer.putInt(score);
            snapshotBuffer.putShort((short) activeEnemyCount);
            for (int i = 0; i < MAX_ENEMIES; i++) {
                if (enemyActive[i]) {
                    snapshotBuffer.putShort((short) i);
                    snapshotBuffer.put(enemyType[i]);
                    snapshotBuffer.putFloat((float) enemyX[i]);
                    snapshotBuffer.putFloat((float) enemyY[i]);
                }
            }
            int payloadEnd = snapshotBuffer.position();
            snapshotBuffer.putInt(0, payloadEnd - 4);
            crc32.reset();
            for (int i = 0; i < payloadEnd; i++) {
                crc32.update(snapshotBuffer.get(i));
            }
            snapshotBuffer.putInt((int) crc32.getValue());
            snapshotBuffer.flip();
            return snapshotBuffer;
        }

        private static double clamp(double v, double min, double max) {
            return Math.max(min, Math.min(max, v));
        }
    }

    public static final class EngineViewport extends Canvas implements Runnable {
        private final SimulationWorld world;
        private final boolean[] keys = new boolean[256];
        private volatile boolean mouseDown = false;
        private volatile int mouseX = SimulationWorld.WIDTH / 2;
        private volatile int mouseY = SimulationWorld.HEIGHT / 2;
        private volatile boolean showProfiler = true;
        private volatile boolean running;
        private Thread loopThread;
        private final long[] tickMicrosHistory = new long[120];
        private int historyIdx = 0;
        private long lastWireBytes = 0;
        private long lastGcAllocEstimate = 0;

        public EngineViewport(SimulationWorld world) {
            this.world = world;
            setPreferredSize(new Dimension(SimulationWorld.WIDTH, SimulationWorld.HEIGHT));
            setIgnoreRepaint(true);
            setFocusable(true);
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    int c = e.getKeyCode();
                    if (c >= 0 && c < keys.length) keys[c] = true;
                    if (c == KeyEvent.VK_R) world.reset(false);
                    if (c == KeyEvent.VK_P) world.reset(true);
                    if (c == KeyEvent.VK_F3) showProfiler = !showProfiler;
                }
                @Override
                public void keyReleased(KeyEvent e) {
                    int c = e.getKeyCode();
                    if (c >= 0 && c < keys.length) keys[c] = false;
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (e.getButton() == MouseEvent.BUTTON1) mouseDown = true;
                }
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (e.getButton() == MouseEvent.BUTTON1) mouseDown = false;
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    mouseX = e.getX();
                    mouseY = e.getY();
                }
                @Override
                public void mouseDragged(MouseEvent e) {
                    mouseX = e.getX();
                    mouseY = e.getY();
                }
            });
        }

        public synchronized void start() {
            if (running) return;
            running = true;
            loopThread = new Thread(this, "deterministic-sim-thread");
            loopThread.start();
        }

        private int sampleCurrentInput() {
            int flags = 0;
            if (keys[KeyEvent.VK_W] || keys[KeyEvent.VK_UP]) flags |= InputCodec.BIT_UP;
            if (keys[KeyEvent.VK_S] || keys[KeyEvent.VK_DOWN]) flags |= InputCodec.BIT_DOWN;
            if (keys[KeyEvent.VK_A] || keys[KeyEvent.VK_LEFT]) flags |= InputCodec.BIT_LEFT;
            if (keys[KeyEvent.VK_D] || keys[KeyEvent.VK_RIGHT]) flags |= InputCodec.BIT_RIGHT;
            if (keys[KeyEvent.VK_SPACE] || mouseDown) flags |= InputCodec.BIT_FIRE;
            if (keys[KeyEvent.VK_SHIFT]) flags |= InputCodec.BIT_DASH;
            return InputCodec.pack(flags, mouseX, mouseY);
        }

        @Override
        public void run() {
            createBufferStrategy(3);
            BufferStrategy bs = getBufferStrategy();
            long prevTime = System.nanoTime();
            double accumulator = 0.0;
            Runtime rt = Runtime.getRuntime();
            while (running) {
                long now = System.nanoTime();
                double frameDelta = (now - prevTime) / 1_000_000_000.0;
                prevTime = now;
                if (frameDelta > 0.25) frameDelta = 0.25;
                accumulator += frameDelta;
                while (accumulator >= SimulationWorld.FIXED_DT) {
                    long heapBefore = rt.totalMemory() - rt.freeMemory();
                    long t0 = System.nanoTime();
                    world.step(sampleCurrentInput());
                    ByteBuffer packet = world.serializeBinarySnapshot();
                    lastWireBytes = packet.remaining();
                    long t1 = System.nanoTime();
                    long heapAfter = rt.totalMemory() - rt.freeMemory();
                    tickMicrosHistory[historyIdx] = (t1 - t0) / 1_000L;
                    historyIdx = (historyIdx + 1) % tickMicrosHistory.length;
                    if (heapAfter >= heapBefore) {
                        lastGcAllocEstimate = heapAfter - heapBefore;
                    }
                    accumulator -= SimulationWorld.FIXED_DT;
                }
                double alpha = accumulator / SimulationWorld.FIXED_DT;
                render(bs, alpha);
                try {
                    Thread.sleep(1L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    running = false;
                }
            }
        }

        private void render(BufferStrategy bs, double alpha) {
            Graphics2D g = (Graphics2D) bs.getDrawGraphics();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(11, 14, 20));
                g.fillRect(0, 0, SimulationWorld.WIDTH, SimulationWorld.HEIGHT);
                if (showProfiler) {
                    g.setColor(new Color(24, 32, 46));
                    for (int x = 0; x < SimulationWorld.WIDTH; x += 64) {
                        g.drawLine(x, 0, x, SimulationWorld.HEIGHT);
                    }
                    for (int y = 0; y < SimulationWorld.HEIGHT; y += 64) {
                        g.drawLine(0, y, SimulationWorld.WIDTH, y);
                    }
                }
                for (int i = 0; i < SimulationWorld.MAX_PARTICLES; i++) {
                    if (!world.partActive[i]) continue;
                    g.setColor(new Color(world.partColor[i]));
                    g.fillRect((int) world.partX[i] - 2, (int) world.partY[i] - 2, 4, 4);
                }
                g.setColor(new Color(96, 211, 255));
                for (int i = 0; i < SimulationWorld.MAX_PROJECTILES; i++) {
                    if (!world.projActive[i]) continue;
                    double ix = lerp(world.projPrevX[i], world.projX[i], alpha);
                    double iy = lerp(world.projPrevY[i], world.projY[i], alpha);
                    g.fillOval((int) (ix - 4), (int) (iy - 4), 8, 8);
                }
                for (int i = 0; i < SimulationWorld.MAX_ENEMIES; i++) {
                    if (!world.enemyActive[i]) continue;
                    double ix = lerp(world.enemyPrevX[i], world.enemyX[i], alpha);
                    double iy = lerp(world.enemyPrevY[i], world.enemyY[i], alpha);
                    int r = (int) world.enemyR[i];
                    Color fill = switch (world.enemyType[i]) {
                        case SimulationWorld.TYPE_DASHER -> new Color(255, 196, 61);
                        case SimulationWorld.TYPE_TANK -> new Color(175, 96, 255);
                        default -> new Color(244, 87, 94);
                    };
                    g.setColor(fill);
                    g.fillOval((int) (ix - r), (int) (iy - r), r * 2, r * 2);
                }
                double px = lerp(world.playerPrevX, world.playerX, alpha);
                double py = lerp(world.playerPrevY, world.playerY, alpha);
                int pr = (int) world.playerRadius;
                g.setColor(world.invulnTimer > 0 ? new Color(180, 255, 210) : new Color(88, 214, 141));
                g.fillOval((int) (px - pr), (int) (py - pr), pr * 2, pr * 2);
                g.setColor(new Color(88, 214, 141, 90));
                g.setStroke(new BasicStroke(1.5f));
                g.drawLine((int) px, (int) py, mouseX, mouseY);
                g.drawOval(mouseX - 8, mouseY - 8, 16, 16);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 15));
                String modeBadge = world.isReplayMode() ? " [DETERMINISTIC REPLAY ACTIVE]" : "";
                g.drawString(
                    String.format("SCORE: %d (x%d)  |  WAVE: %d  |  HP: %d%%  |  TICK: %d%s",
                        world.score, world.combo, world.wave, world.playerHp, world.tick, modeBadge),
                    16, 26
                );
                if (showProfiler) {
                    renderTelemetryOverlay(g);
                }
                if (world.gameOver) {
                    g.setColor(new Color(0, 0, 0, 185));
                    g.fillRect(0, 0, SimulationWorld.WIDTH, SimulationWorld.HEIGHT);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Monospaced", Font.BOLD, 30));
                    g.drawString("SIMULATION TERMINATED — FINAL SCORE: " + world.score, 210, 320);
                    g.setFont(new Font("Monospaced", Font.PLAIN, 17));
                    g.drawString("Press [R] for New Run   |   Press [P] for Deterministic Replay (" + world.getRecordedTicks() + " ticks)", 220, 360);
                }
            } finally {
                g.dispose();
            }
            bs.show();
        }

        private void renderTelemetryOverlay(Graphics2D g) {
            int boxX = 16, boxY = 44, boxW = 430, boxH = 168;
            g.setColor(new Color(10, 14, 22, 210));
            g.fillRect(boxX, boxY, boxW, boxH);
            g.setColor(new Color(55, 75, 105));
            g.drawRect(boxX, boxY, boxW, boxH);
            long sumUs = 0, maxUs = 0;
            for (long v : tickMicrosHistory) {
                sumUs += v;
                if (v > maxUs) maxUs = v;
            }
            double avgUs = sumUs / (double) tickMicrosHistory.length;
            g.setFont(new Font("Monospaced", Font.PLAIN, 12));
            g.setColor(new Color(140, 220, 255));
            g.drawString("ENGINE TELEMETRY [F3 Toggle | P Replay | R Reset]", boxX + 10, boxY + 20);
            g.setColor(new Color(215, 225, 235));
            g.drawString(String.format("Sim Tick Avg / Max : %.1f us / %d us (Budget: 16,667 us)", avgUs, maxUs), boxX + 10, boxY + 40);
            g.drawString(String.format("Heap Delta / Tick  : %d bytes (Zero-Alloc Hot Loop)", lastGcAllocEstimate), boxX + 10, boxY + 58);
            g.drawString(String.format("Spatial Grid Checks: %d vs %d Brute-Force", world.broadphaseChecks, world.bruteForceEquivalentChecks), boxX + 10, boxY + 76);
            g.drawString(String.format("NIO Binary Snapshot: %d bytes + CRC32", lastWireBytes), boxX + 10, boxY + 94);
            g.drawString(String.format("FNV-1a State Hash  : 0x%016X", world.stateHash), boxX + 10, boxY + 112);
            g.setColor(new Color(88, 214, 141));
            for (int i = 0; i < tickMicrosHistory.length - 1; i++) {
                int idx1 = (historyIdx + i) % tickMicrosHistory.length;
                int idx2 = (historyIdx + i + 1) % tickMicrosHistory.length;
                int y1 = boxY + boxH - 10 - (int) Math.min(36, tickMicrosHistory[idx1] / 15);
                int y2 = boxY + boxH - 10 - (int) Math.min(36, tickMicrosHistory[idx2] / 15);
                g.drawLine(boxX + 10 + i * 3, y1, boxX + 13 + i * 3, y2);
            }
        }

        private static double lerp(double a, double b, double alpha) {
            return a + (b - a) * alpha;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationWorld world = new SimulationWorld(0xCAFEBABE12345678L);
            EngineViewport viewport = new EngineViewport(world);
            JFrame frame = new JFrame("Zero-Dependency Deterministic Java Simulation Engine");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(viewport);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            viewport.start();
            viewport.requestFocusInWindow();
        });
    }
}
