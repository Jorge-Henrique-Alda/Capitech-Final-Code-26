package frc.robot;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj.XboxController;

import frc.robot.Autonomous.AutonomousManager;

import frc.robot.Subsystems.Driver.DriverSubsystem;
import frc.robot.Subsystems.Intake.IntakeSubsystem;
import frc.robot.Subsystems.Shooter.ShooterSubsystem;
import frc.robot.Subsystems.Indexter.IndexterSubsystem;

public class Robot extends TimedRobot {

    // === OPÇÕES DE AUTONOMOUS ===
    private static final String kDefaultAuto = "DEFAULT";
    private static final String kCustomAuto1 = "AUTO_1";

    private String m_autoSelected;

    private final SendableChooser<String> m_chooser =
            new SendableChooser<>();

    private final DriverSubsystem drivetrain = new DriverSubsystem();
    private final IntakeSubsystem intake = new IntakeSubsystem();
    private final ShooterSubsystem shooter = new ShooterSubsystem();
    private final IndexterSubsystem indexter = new IndexterSubsystem();

    // === AUTONOMOUS MANAGER ===
    private final AutonomousManager autonomous =
            new AutonomousManager(
                    drivetrain,
                    intake,
                    indexter,
                    shooter);

    private final XboxController controller1 = new XboxController(0);

    private enum Modo {
        OFF,
        LOW,
        INTAKE,
        SHOOTER,
        OUTTAKE,
        INDEXTER
    }

    private Modo modo = Modo.OFF;
    private boolean lastRightTriggerState = false;

    private void setModo(Modo novo) {

        intake.setOFF();
        indexter.setOFF();
        shooter.setOFF();

        switch (novo) {

            case INTAKE:
                intake.setIntake();

                break;

            case SHOOTER:
                shooter.setShooter();

                break;


            case OUTTAKE:
                intake.setOuttake();
                indexter.setOuttake();
                shooter.setOuttake();

                break;


            case LOW:
                intake.setLOW();
                indexter.setLOW();
                shooter.setLOW();

                break;

            case OFF:
                intake.setOFF();
                indexter.setOFF();
                shooter.setOFF();
                break;

                case INDEXTER:
                      intake.setOFF();
                indexter.setIndexter();
                shooter.setOFF();
        }
    }

    public Robot() {

        m_chooser.setDefaultOption(
                "Default Auto",
                kDefaultAuto);

        m_chooser.addOption(
                "Auto 1",
                kCustomAuto1);

        SmartDashboard.putData(
                "Auto choices",
                m_chooser);
    }

    @Override
    public void robotPeriodic() {

        // Execução manual das State Machines
        intake.periodic();
        indexter.periodic();
        shooter.periodic();
    }

    @Override
    public void autonomousInit() {

        setModo(Modo.OFF);
        drivetrain.stop();

        m_autoSelected = m_chooser.getSelected();

        if (m_autoSelected == null) {
            m_autoSelected = kDefaultAuto;
        }

        System.out.println(
                "Auto selected: " + m_autoSelected
        );

        autonomous.start(m_autoSelected);
    }

    @Override
    public void autonomousPeriodic() {

        autonomous.periodic();
    }

    @Override
    public void teleopInit() {

        autonomous.stop();

        setModo(Modo.OFF);

        lastRightTriggerState =
                controller1.getRightTriggerAxis() > 0.5;
    }


    @Override
    public void teleopPeriodic() {

        double velocidade =
                -MathUtil.applyDeadband(
                        controller1.getLeftY(), 0.1);

        double giro =
                -MathUtil.applyDeadband(
                        controller1.getRightX(), 0.1);

        drivetrain.arcadeDrive(velocidade, giro);

        boolean currentA = controller1.getAButton();
        boolean currentB = controller1.getBButton();
        boolean currentX = controller1.getXButton();
        boolean currentY = controller1.getYButton();
        boolean currentRB = controller1.getRightBumperButton();

        boolean pressedA = controller1.getAButtonPressed();
        boolean pressedB = controller1.getBButtonPressed();
        boolean pressedX = controller1.getXButtonPressed();
        boolean pressedY = controller1.getYButtonPressed();
        boolean pressedRB = controller1.getRightBumperButtonPressed();

        boolean currentRT =
                controller1.getRightTriggerAxis() > 0.5;

        boolean pressedRT =
                currentRT && !lastRightTriggerState;

        lastRightTriggerState = currentRT;

        if (pressedB) {

            setModo(Modo.OFF);

        } else if (pressedX) {

            setModo(Modo.LOW);

        } else if (pressedY) {

            setModo(
                    modo == Modo.INTAKE ? Modo.OFF : Modo.INTAKE);

        } else if (pressedA) {

            setModo(
                    modo == Modo.OUTTAKE ? Modo.OFF : Modo.OUTTAKE);

        } else if (pressedRT) {

            setModo(
                    modo == Modo.SHOOTER ? Modo.OFF : Modo.SHOOTER);
        }
        else if (pressedRB) {

            setModo(
                    modo == Modo.INDEXTER ? Modo.OFF : Modo.INDEXTER);
        }

        SmartDashboard.putBoolean("C1 A", currentA);
        SmartDashboard.putBoolean("C1 B", currentB);
        SmartDashboard.putBoolean("C1 X", currentX);
        SmartDashboard.putBoolean("C1 Y", currentY);
        SmartDashboard.putBoolean("C1 RT", currentRT);
        SmartDashboard.putBoolean("C1 RB", currentRB);

        SmartDashboard.putString(
                "Teleop Mode",
                modo.toString());
    }

    @Override
    public void disabledInit() {

        autonomous.stop();

        setModo(Modo.OFF);

        drivetrain.stop();
    }

    @Override
    public void disabledPeriodic() {}

    @Override
    public void testInit() {}

    @Override
    public void testPeriodic() {}

    @Override
    public void simulationInit() {}

    @Override
    public void simulationPeriodic() {}
}