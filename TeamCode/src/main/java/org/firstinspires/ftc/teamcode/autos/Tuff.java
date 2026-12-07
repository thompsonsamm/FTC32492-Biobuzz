package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;

import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;

@Autonomous(name = "Tuff", group = "Autonomous", preselectTeleOp = "teleop1")
public class Tuff extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();


    private final Pose start = poseFactory.of(82, 130, 90);
    private final Pose path1 = poseFactory.of(82, 127, 90);
    private final Pose point2Start = poseFactory.of(82, 127, 90);
    private final Pose point2 = poseFactory.of(130, 127, 45);
    private final Pose point3 = poseFactory.of(132, 129, 90);
    private final Pose moveToLZStart = poseFactory.of(82, 130, 90);
    private final Pose moveToLZ = poseFactory.of(125, 40, 180);
    private final Pose moveToLZControl1 = poseFactory.of(130, 100, 0);

    private Launcher launcher = new Launcher();
    private Intake intake = new Intake();

    // Autonomous routine
    public Command autoRoutine() {
        ElapsedTime timer = new ElapsedTime();
        return sequential(
                launcher.shootCommand(7.0),
                follow(follower, moveForward()).setDone(() -> timer.seconds() >= 5),
                intake.intake(0, true),
                instant(timer::reset),
                follow(follower, moveToPickup())
                        .setDone(() -> timer.seconds() >= 5),
                instant(timer::reset),
                follow(follower, moveMeow())
                        .setDone(() -> timer.seconds() >= 5),
                instant(timer::reset),
                follow(follower, moveBackToHive()).setDone(() -> timer.seconds() >= 5),
                intake.intake(0, false),
                launcher.shootCommand(4.0),
                follow(follower, moveToLZ())
//                hold(follower)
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
        launcher.TARGET_VELOCITY = 1190;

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


    public Path moveForward() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path moveToPickup() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);
    }

    public Path moveMeow() {
        return Paths.line(point2, point3).linear(point2, point3);
    }

    public Path moveBackToHive() {
        return Paths.line(point3, start).constant(start);
    }
    public Path moveToLZ() {
        return Paths.curve(moveToLZStart, moveToLZControl1, moveToLZ).linear(moveToLZStart, moveToLZ);
    }
}
