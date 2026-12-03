package frc.robot.Subsystems.Indexter;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;

public class IndexterSubsystem extends SubsystemBase {

    private final SparkMax Indexter06Max =
            new SparkMax(6, MotorType.kBrushless);

    private Idstate currentIdstate = Idstate.OFF;

    public enum Idstate {
        OFF,
        LOW,
        OUTTAKE,
        INDEXTER
    }

    public IndexterSubsystem() {

        SparkMaxConfig Indexter06Config = new SparkMaxConfig();

        Indexter06Config.idleMode(IdleMode.kCoast);

        Indexter06Max.configure(
                Indexter06Config,
                ResetMode.kResetSafeParameters,
                PersistMode.kPersistParameters
        );
    }

    // Alterna entre OUTTAKE e LOW
    public void toggleOuttake() {

        if (currentIdstate == Idstate.OUTTAKE) {

            currentIdstate = Idstate.LOW;

        } else {

            currentIdstate = Idstate.OUTTAKE;
        }
    }

    public void toggleIndexter() {
    if (currentIdstate == Idstate.INDEXTER) {
        currentIdstate = Idstate.OFF;   // antes era LOW
    } else {
        currentIdstate = Idstate.INDEXTER;
    }
}

public Idstate getState() {
    return currentIdstate;
}

    public void setIndexter() {
        currentIdstate = Idstate.INDEXTER;
    }

    public void setOuttake() {

        currentIdstate = Idstate.OUTTAKE;
    }

    public void setLOW() {

        currentIdstate = Idstate.LOW;
    }

    public void setOFF() {

        currentIdstate = Idstate.OFF;
    }

    @Override
    public void periodic() {

        switch (currentIdstate) {

            case OFF:

                Indexter06Max.set(0);

                break;


            case LOW:

                Indexter06Max.set(0.25);

                break;


            case INDEXTER:

                Indexter06Max.set(0.6);

                break;


            case OUTTAKE:

                Indexter06Max.set(-0.5);

                break;
        }
    }
    @Override
    public void simulationPeriodic() {

    }
}