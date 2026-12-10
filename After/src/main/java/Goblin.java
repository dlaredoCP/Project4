import processing.core.PImage;

import java.util.List;
import java.util.Optional;

public class Goblin extends Movable {
    private  ImageStore imageStore;

    public static final String GOBLIN_KEY = "goblin";

    public Goblin(String id, Point position, List<PImage> images, double actionPeriod, double animationPeriod) {
        super(id, position, images, actionPeriod, animationPeriod);
    }

    @Override
    public void executeActivity(WorldModel world, ImageStore imageStore, EventScheduler scheduler) {
        Optional<Entity> target = world.findNearest(this.getPosition(), List.of(House.class));
        if (target.isPresent()) {
            Point tgtPos = target.get().getPosition();
            if (this.moveTo(world, target.get(), scheduler)) {
                Background destroyedHouse = new Background("explosion", imageStore.getImageList("explosion"));
                world.setBackgroundCell(tgtPos, destroyedHouse);
            }
        }
        scheduler.scheduleEvent(this, new Activity(this, world, imageStore), this.getActionPeriod());
    }

    @Override
    public boolean moveTo(WorldModel world, Entity target, EventScheduler scheduler) {
        if (this.getPosition().adjacent(target.getPosition())) {
            world.removeEntity(scheduler, target);
            return true;
        }
        Point nextPos = this.nextPosition(world, target.getPosition());
        if (!this.getPosition().equals(nextPos)) {
            world.moveEntity(scheduler, this, nextPos);
        }
        return false;
    }
}