package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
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

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

@Autonomous(name = "LeftSideFlower", group = "Autonomous")
public class LeftSideFlower extends LinearOpMode {
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(82.75, 7.75, 270);
    private final Pose waitBefore = poseFactory.of(82.75, 7.75, 270);
    private final Pose moveStrafe = poseFactory.of(94.75, 7.75, 180);
    private final Pose moveToLZ = poseFactory.of(133.75, 34.75, -145.3048);

    private Intake intake = new Intake();

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, waitBefore()),
                follow(follower, moveStrafe()),
                intake.intake(7, true),

                follow(follower, moveToLZ())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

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

    public Path moveStrafe() {
        return Paths.line(waitBefore, moveStrafe).reverseTangent();
    }

    public Path moveToLZ() {
        return Paths.line(moveStrafe, moveToLZ).reverseTangent();
    }
}
