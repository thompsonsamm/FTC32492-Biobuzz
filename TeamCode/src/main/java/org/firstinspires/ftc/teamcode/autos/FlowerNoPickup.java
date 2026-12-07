package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;

@Autonomous(name = "FlowerNoPickup", group = "Autonomous", preselectTeleOp = "teleop1")
public class FlowerNoPickup extends LinearOpMode {
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(82.75, 7.75, 270);
    private final Pose waitBefore = poseFactory.of(82.75, 9.75, 300);
    private final Pose moveToLZ = poseFactory.of(124, 24, 180);

    private Intake intake = new Intake();
    private Launcher launcher = new Launcher();

    // Autonomous routine
    public Command autoRoutine() {
        ElapsedTime timer = new ElapsedTime();
        return sequential(
                waitMs(15_000.0),
                launcher.shootCommand(7.0),
                instant(timer::reset),
                follow(follower, waitBefore()).setDone(() -> timer.seconds() >= 2),
                follow(follower, moveToLZ())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        intake.init(hardwareMap);
        launcher.init(hardwareMap);
        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path waitBefore() {
        return Paths.line(start, waitBefore).linear(start, waitBefore);
    }

    public Path moveToLZ() {
        return Paths.line(waitBefore, moveToLZ).linear(waitBefore, moveToLZ);
    }
}
