import java.awt.*;

public class Ball {

    private float x;
    private float y;
    private float velx;
    private float vely;

    private final float mass;
    private final float radius;

    public boolean isColliding = false;

    public Ball(float startX, float startY, int size) {
        this.x = startX;
        this.y = startY;

        this.radius = size / 2f;
        this.mass = size;

        velx = (float)Math.random() * 4 - 2;
        vely = (float)Math.random() * 4 - 2;
    }

    public void update() {
        applyForce();
    }

    void applyForce() {
        x += velx;
        y += vely;
    }

    /**
     * @return The standard mathmatical equation for a circle along our graph.
     * (x-a)^2 + (y-b)^2 = r^2
     *
     */
    public String plot(Graph g){
        return "(x+"+g.RowFromX((int) -this.x)+")^2+(y-"+g.ColFromY((int) this.y)+")^2="+ this.radius+"^2";
    }

    public void drawBall(Graphics g, Graph r) {
        int drawX = (int)(x - radius);
        int drawY = (int)(y - radius);

        g.setColor(isColliding ? Color.RED : Color.BLACK);
        g.drawOval(drawX, drawY, (int)(radius * 2), (int)(radius * 2));
        g.drawString(plot(r), drawX, drawY);

        update();
    }

    // ---------------------------------------------------------
    // BALL — BALL COLLISION
    // ---------------------------------------------------------
    public boolean isColliding(Ball other) {
        float dx = this.x - other.x;
        float dy = this.y - other.y;
        float distSq = dx*dx + dy*dy;
        float minDist = this.radius + other.radius;
        this.isColliding = distSq <= minDist * minDist;
        return isColliding;
    }



    // ---------------------------------------------------------
    // BALL — BALL RESOLUTION
    // ---------------------------------------------------------
    public void resolveCollision(Ball other) {
        float dx = other.x - this.x;
        float dy = other.y - this.y;

        float distance = (float)Math.sqrt(dx*dx + dy*dy);
        float minDist = this.radius + other.radius;

        if (distance == 0) return;

        if (distance < minDist) {
            float overlap = (minDist - distance);

            float nx = dx / distance;
            float ny = dy / distance;

            float totalMass = this.mass + other.mass;

            this.x -= nx * overlap * (other.mass / totalMass);
            this.y -= ny * overlap * (other.mass / totalMass);

            other.x += nx * overlap * (this.mass / totalMass);
            other.y += ny * overlap * (this.mass / totalMass);
        }
    }

    public void bounceOffWall(int wallDegree) {

        // Convert degrees to radians
        double rad = Math.toRadians(wallDegree);

        // A wall pointing at angle θ has a normal at θ + 90°
        float nx = (float)Math.cos(rad + Math.PI / 2);
        float ny = (float)Math.sin(rad + Math.PI / 2);

        // Normalize (just to be safe)
        float len = (float)Math.sqrt(nx*nx + ny*ny);
        nx /= len;
        ny /= len;

        // Dot product of velocity with the normal
        float dot = velx * nx + vely * ny;

        // Reflection: v' = v - 2 * (v·n) * n
        velx = velx - 2 * dot * nx;
        vely = vely - 2 * dot * ny;
    }


    public void transferEnergy(Ball other) {
        float dx = other.x - this.x;
        float dy = other.y - this.y;
        float distance = (float)Math.sqrt(dx*dx + dy*dy);

        if (distance == 0) return;

        float nx = dx / distance;
        float ny = dy / distance;
        float tx = -ny;
        float ty = nx;

        float v1n = nx * this.velx + ny * this.vely;
        float v1t = tx * this.velx + ty * this.vely;

        float v2n = nx * other.velx + ny * other.vely;
        float v2t = tx * other.velx + ty * other.vely;

        float m1 = this.mass;
        float m2 = other.mass;

        float v1nAfter = (v1n * (m1 - m2) + 2 * m2 * v2n) / (m1 + m2);
        float v2nAfter = (v2n * (m2 - m1) + 2 * m1 * v1n) / (m1 + m2);

        this.velx = v1nAfter * nx + v1t * tx;
        this.vely = v1nAfter * ny + v1t * ty;

        other.velx = v2nAfter * nx + v2t * tx;
        other.vely = v2nAfter * ny + v2t * ty;
    }

    public void bounceOff(){
       // velx=-velx;
       // vely=-vely;
    }

    public float getX() { return x; }
    public float getY() { return y; }

}
