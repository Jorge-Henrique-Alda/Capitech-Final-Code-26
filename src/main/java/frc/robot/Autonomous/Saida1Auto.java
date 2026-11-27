package frc.robot.Autonomous;

import edu.wpi.first.wpilibj.Timer;

import frc.robot.Subsystems.Driver.DriverSubsystem;
import frc.robot.Subsystems.IndexterS.IndexterSSubsystem;
import frc.robot.Subsystems.Intake.IntakeSubsystem;
import frc.robot.Subsystems.Shooter.ShooterSubsystem;
import frc.robot.Subsystems.Indexter.IndexterSubsystem;

public class Saida1Auto implements AutonomousRoutine {

    private final DriverSubsystem drivetrain;
    private final IntakeSubsystem intake;
    private final ShooterSubsystem shooter;
    private final IndexterSubsystem indexter;
    private final IndexterSSubsystem indexterShooter;


    // === TEMPORIZADOR ===
    private final Timer timer = new Timer();

    // === STATE MACHINE ===
    // (INTAKE, INDEXTER e SHOOTER ainda não são usados por esta rotina; ficam reservados para etapas futuras.)
    private enum AutoState {
        PREPARING,
        DRIVER,
        INTAKE,
        INDEXTER,
        SHOOTER,
        FINISH
    }

    private AutoState currentState = AutoState.FINISH;


    // === CONSTRUTOR ===
    public Saida1Auto(DriverSubsystem drivetrain,
                      IntakeSubsystem intake,
                      IndexterSubsystem indexter,
                      ShooterSubsystem shooter, IndexterSSubsystem indexterShooter) {
        this.drivetrain = drivetrain;
        this.intake = intake;
        this.indexter = indexter;
        this.indexterShooter = indexterShooter;
        this.shooter = shooter;
    }


    // === INICIAR AUTONOMOUS ===
    @Override
    public void start() {
        drivetrain.stop();

        intake.setOFF();
        indexter.setOFF();
        indexterShooter.setOFF();
        shooter.setOFF();

        currentState = AutoState.PREPARING;

        timer.restart();
    }


    // === EXECUTAR STATE MACHINE ===
    @Override
    public void periodic() {

        switch (currentState) {

            case PREPARING:

                drivetrain.stop();


                if (timer.hasElapsed(0.25)) {
                    intake.setLOW();
                    indexter.setLOW();
                    indexterShooter.setLOW();
                    shooter.setLOW();

                    timer.restart();

                    currentState = AutoState.DRIVER;
                }
                break;

            case DRIVER:

                if (timer.hasElapsed(1)) {

                    drivetrain.stop();

                    intake.setOFF();
                    indexter.setOFF();
                    indexterShooter.setOFF();
                    shooter.setOFF();

                    timer.stop();

                    currentState = AutoState.FINISH;
                }
                else {
                    drivetrain.arcadeDrive(0.5, 0.0, false);

                    intake.setLOW();
                    indexter.setLOW();
                    indexterShooter.setLOW();
                    shooter.setLOW();
                }

                break;

            case FINISH:

                drivetrain.stop();

                intake.setOFF();
                indexter.setOFF();
                indexterShooter.setOFF();
                shooter.setOFF();

                break;
        }
    }


    // === VERIFICAR FINALIZAÇÃO ===
    @Override
    public boolean isFinished() {

        return currentState == AutoState.FINISH;
    }


    // === ENCERRAR AUTONOMOUS ===
    @Override
    public void end() {
        timer.stop();

        drivetrain.stop();

        intake.setOFF();
        indexter.setOFF();
        indexterShooter.setOFF();
        shooter.setOFF();

        currentState = AutoState.FINISH;
    }
}
