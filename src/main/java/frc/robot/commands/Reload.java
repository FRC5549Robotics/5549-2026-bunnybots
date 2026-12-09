package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.RunCommand;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import edu.wpi.first.wpilibj2.command.WaitCommand;
import frc.robot.subsystems.EndEffector;
import frc.robot.subsystems.elevator;
import frc.robot.subsystems.groundIntake;

public class Reload extends SequentialCommandGroup {
  public Reload(elevator m_elevator, groundIntake m_groundIntake, EndEffector m_endEffector) {
    addCommands(
        new RunCommand(m_elevator:: level1, m_elevator).withTimeout(1.5),
        new RunCommand(m_groundIntake::PivotDown, m_groundIntake).withTimeout(3),
        new InstantCommand(m_groundIntake::Off, m_groundIntake).withTimeout(0.1),
        new RunCommand(m_elevator::goDown, m_elevator).withTimeout(3),
        new InstantCommand(m_elevator::stop, m_elevator).withTimeout(0.1),
        new InstantCommand(m_groundIntake::Intake, m_groundIntake).alongWith(new InstantCommand(m_endEffector::intake, m_endEffector)).withTimeout(3),
        new InstantCommand(m_groundIntake::Off, m_groundIntake).withTimeout(0.1),
        new InstantCommand(m_endEffector::off, m_endEffector).withTimeout(0.1),
        new RunCommand(m_elevator::goUp, m_elevator).withTimeout(3),
        new InstantCommand(m_elevator::stop, m_elevator).withTimeout(0.1),
        new RunCommand(m_groundIntake::PivotUp, m_groundIntake).withTimeout(3),
        new InstantCommand(m_groundIntake::Off , m_groundIntake).withTimeout(0.1)
    );
  }
}
