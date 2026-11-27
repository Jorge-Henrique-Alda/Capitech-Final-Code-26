package frc.robot.Autonomous;

import frc.robot.Subsystems.Driver.DriverSubsystem;
import frc.robot.Subsystems.IndexterS.IndexterSSubsystem;
import frc.robot.Subsystems.Intake.IntakeSubsystem;
import frc.robot.Subsystems.Shooter.ShooterSubsystem;
import frc.robot.Subsystems.Indexter.IndexterSubsystem;

public class AutonomousManager {

    // === SUBSYSTEMS ===
    private final DriverSubsystem drivetrain;
    private final IntakeSubsystem intake;
    private final IndexterSubsystem indexter;
    private final ShooterSubsystem shooter;
    private final IndexterSSubsystem indexterShooter;

    // === AUTONOMOUS ATUAL ===
    private AutonomousRoutine activeRoutine;

    public AutonomousManager(DriverSubsystem drivetrain, IntakeSubsystem intake, IndexterSubsystem indexter, IndexterSSubsystem indexterShooter, ShooterSubsystem shooter) {

        this.drivetrain = drivetrain;
        this.intake = intake;
        this.indexter = indexter;
        this.shooter = shooter;
        this.indexterShooter = indexterShooter;
    }
    // === INICIAR AUTONOMOUS ===
    public void start(String selectedAuto) {

        // Encerra qualquer rotina anterior
        stop();

        // Seleciona a rotina
        switch (selectedAuto == null ? "" : selectedAuto) {
            case "AUTO_1":
                activeRoutine = new Saida1Auto(
                        drivetrain,
                        intake,
                        indexter,
                        shooter,
                        indexterShooter
                );

                break;

            // "Default Auto" não executa nada de propósito. Para andar no autônomo, selecione "Auto 1" no dashboard.
            case "DEFAULT":
                activeRoutine = null;
                break;

        }
        if (activeRoutine != null) {
            activeRoutine.start();
        }
    }

    // === ATUALIZAR AUTONOMOUS ===
    public void periodic() {
        if (activeRoutine == null) {
            drivetrain.arcadeDrive(0.0, 0.0);
            return;
        }
        activeRoutine.periodic();

        if (activeRoutine.isFinished()) {
            activeRoutine.end();

            activeRoutine = null;
        }
    }

    // === ENCERRAR AUTONOMOUS ===
    public void stop() {
        if (activeRoutine != null) {
            activeRoutine.end();

            activeRoutine = null;
        }

        drivetrain.stop();

        intake.setOFF();
        indexter.setOFF();
        shooter.setOFF();
        indexterShooter.setOFF();

    }
}