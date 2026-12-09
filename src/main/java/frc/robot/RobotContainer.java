// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.Autos;
import frc.robot.commands.Reload;
import edu.wpi.first.math.kinematics.Odometry;
import edu.wpi.first.wpilibj.PS4Controller.Button;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.RunCommand;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.subsystems.elevator;
import frc.robot.subsystems.groundIntake;
import frc.robot.subsystems.EndEffector;
import frc.robot.subsystems.CommandSwerveDrivetrain;
import frc.robot.commands.Reload;
import frc.robot.generated.TunerConstants;
import edu.wpi.first.wpilibj2.command.sysid.SysIdRoutine.Direction;
import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;

import static edu.wpi.first.units.Units.MetersPerSecond;

import java.time.Instant;

import com.fasterxml.jackson.databind.util.Named;
import com.pathplanner.lib.auto.NamedCommands;
import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.commands.PathPlannerAuto;


/**
 * This class is where the bulk of the robot should be declared. Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of the robot (including
 * subsystems, commands, and trigger mappings) should be declared here.
 */
public class RobotContainer {
  // The robot's subsystems and commands are defined here...
  private final elevator m_elevator = new elevator();
  private final groundIntake m_groundIntake = new groundIntake();
  private final EndEffector m_endEffector = new EndEffector();
  public final CommandSwerveDrivetrain drivetrain = TunerConstants.createDrivetrain();
  // Replace with CommandPS4Controller or CommandJoystick if needed
  private final CommandXboxController m_driver =
      new CommandXboxController(OperatorConstants.kDriverControllerPort);
  private final CommandXboxController m_operatorController = new CommandXboxController(OperatorConstants.kOperatorControllerPort);

  private double MaxSpeed = 1.0 * TunerConstants.kSpeedAt12Volts.in(MetersPerSecond); // kSpeedAt12Volts desired top speed
  private double MaxAngularRate = 1.0 * TunerConstants.kSpeedAt12Volts.in(MetersPerSecond); // kSpeedAt12Volts desired top speed
  private final SwerveRequest.FieldCentric drive = new SwerveRequest.FieldCentric()
    .withDeadband(MaxSpeed * 0.1)
    .withRotationalDeadband(MaxAngularRate * 0.1)
    .withDriveRequestType(DriveRequestType.OpenLoopVoltage);
  private SendableChooser<Command> autoChooser;
  

  /** The container for the robot. Contains subsystems, OI devices, and commands. */
  public RobotContainer() {
    // Configure the trigger bindings
    configureBindings();

    

    NamedCommands.registerCommand("Level1", new InstantCommand(m_elevator::level1));
    NamedCommands.registerCommand("Level2", new InstantCommand(m_elevator::level2));
    NamedCommands.registerCommand("Outpost", new InstantCommand(m_elevator::outpost));
    //NamedCommands.registerCommand("LevelIntake", new InstantCommand(m_elevator::levelIntake));
    NamedCommands.registerCommand("IntakeEE", new InstantCommand(m_endEffector::intake));
    NamedCommands.registerCommand("OuttakeEE", new InstantCommand(m_endEffector::outake));
    NamedCommands.registerCommand("PivotUp", new InstantCommand(m_groundIntake::PivotUp));
    NamedCommands.registerCommand("PivotDown", new InstantCommand(m_groundIntake::PivotDown));
    // NamedCommands.registerCommand("OvenPosition", new InstantCommand(m_groundIntake::GoToOven));
    NamedCommands.registerCommand("IntakeG", new InstantCommand(m_groundIntake::Intake));
    //NamedCommands.registerCommand("wait", new InstantCommand(drivetrain::stopDriving));

    SendableChooser<Boolean> flipChooser = new SendableChooser<>();
        flipChooser.setDefaultOption("Not Flipped", false);
        flipChooser.addOption("Flipped", true);
        SmartDashboard.putData("Flip Chooser", flipChooser);

        flipChooser.onChange((Boolean flip) -> {
        autoChooser = AutoBuilder.buildAutoChooserWithOptionsModifier(
                autoStream -> autoStream.map(auto -> new PathPlannerAuto(auto.getName(), flip))
            );
            SmartDashboard.putData("Auto Chooser", autoChooser);
        });

        autoChooser = AutoBuilder.buildAutoChooserWithOptionsModifier(
            autoStream -> autoStream.map(
                auto -> new PathPlannerAuto(auto.getName(), flipChooser.getSelected())
            )
        );
        SmartDashboard.putData("Auto Chooser", autoChooser);



  }

  /**
   * Use this method to define your trigger->command mappings. Triggers can be created via the
   * {@link Trigger#Trigger(java.util.function.BooleanSupplier)} constructor with an arbitrary
   * predicate, or via the named factories in {@link
   * edu.wpi.first.wpilibj2.command.button.CommandGenericHID}'s subclasses for {@link
   * CommandXboxController Xbox}/{@link edu.wpi.first.wpilibj2.command.button.CommandPS4Controller
   * PS4} controllers or {@link edu.wpi.first.wpilibj2.command.button.CommandJoystick Flight
   * joysticks}.
   */
  private void configureBindings() {
    // Schedule `ExampleCommand` when `exampleCondition` changes to `true`
    /*new Trigger(m_exampleSubsystem::exampleCondition)
        .onTrue(new ExampleCommand(m_exampleSubsystem));

    // Schedule `exampleMethodCommand` when the Xbox controller's B button is pressed,
    // cancelling on release.
    m_driverController.b().whileTrue(m_exampleSubsystem.exampleMethodCommand());
    */

    // This is moving the elevator
    // Right joystick : Elevator Up

    //sequential command)
    //m_operatorController.rightBumper().onTrue(new Reload(m_elevator, m_groundIntake, m_endEffector));

    m_operatorController.rightBumper().onTrue(new InstantCommand(m_groundIntake::Outtake)).onFalse(new InstantCommand(m_groundIntake::Off));

    m_operatorController.axisGreaterThan(1, OperatorConstants.JOYSTICK_DEADBAND).onTrue(new InstantCommand(m_elevator::goDown)).onFalse(new InstantCommand(m_elevator::stop));
    // // Right joystick : Elevator Down
    m_operatorController.axisLessThan(1, -OperatorConstants.JOYSTICK_DEADBAND).onTrue(new InstantCommand(m_elevator::goUp)).onFalse(new InstantCommand(m_elevator::stop));

    // This is moving the elevator
// Button A - Level 1
m_operatorController.button(1)
    .whileTrue(new RunCommand(m_elevator::level1, m_elevator))
    .onFalse(new InstantCommand(m_elevator::stop, m_elevator));

// Button B - Level 2
m_operatorController.button(2)
    .whileTrue(new RunCommand(m_elevator::level2, m_elevator))
    .onFalse(new InstantCommand(m_elevator::stop, m_elevator));

// Button X - Level 3
m_operatorController.button(3)
    .whileTrue(new RunCommand(m_elevator::outpost, m_elevator))
    .onFalse(new InstantCommand(m_elevator::stop, m_elevator));    // Button-Y : Elevator Intake
   // m_operatorController.button(4).onTrue(new InstantCommand(m_elevator::levelIntake)).onFalse(new InstantCommand(m_elevator::stop));
    m_operatorController.button(7).onTrue(new InstantCommand(m_elevator::ResetEncoder));
    // This is moving the ground intake
    // Left bumper : Ground Intake
    m_operatorController.leftBumper().onTrue(new InstantCommand(m_groundIntake::Intake)).onFalse(new InstantCommand(m_groundIntake::Off));
    // Right bumper : Ground Intake Go to oven position
    // m_operatorController.rightBumper().onTrue(new InstantCommand(m_groundIntake::GoToOven)).onFalse(new InstantCommand(m_groundIntake::Off));

// Right Bumper - Reload
    



    // Old code
    // Left joystick : Ground Intake Pivot Up
    // m_operatorController.axisLessThan(1, -OperatorConstants.JOYSTICK_DEADBAND).onTrue(new RunCommand(m_groundIntake::PivotUp)).onFalse(new InstantCommand(m_groundIntake::Off));
    // // Left joystick : Ground Intake Pivot Down
    // m_operatorController.axisGreaterThan(1, OperatorConstants.JOYSTICK_DEADBAND).onTrue(new RunCommand(m_groundIntake::PivotDown)).onFalse(new InstantCommand(m_groundIntake::Off));
    

    m_operatorController.button(8).onTrue(drivetrain.runOnce(drivetrain::seedFieldCentric));


    // Test code
    m_operatorController.axisGreaterThan(5, OperatorConstants.JOYSTICK_DEADBAND).onTrue(new InstantCommand(m_groundIntake::PivotDown)).onFalse(new InstantCommand(m_groundIntake::Off));
    // // Right joystick : Elevator Down
    m_operatorController.axisLessThan(5, -OperatorConstants.JOYSTICK_DEADBAND).onTrue(new InstantCommand(m_groundIntake::PivotUp)).onFalse(new InstantCommand(m_groundIntake::Off));

    // This is moving the end effector
    // Left trigger : End Effector Intake
    m_operatorController.axisGreaterThan(2, OperatorConstants.JOYSTICK_DEADBAND).onTrue(new InstantCommand(m_endEffector::intake)).onFalse(new InstantCommand(m_endEffector::off));
    // Right trigger : End Effector Outake
    m_operatorController.axisGreaterThan(3, OperatorConstants.JOYSTICK_DEADBAND).onTrue(new InstantCommand(m_endEffector::outake)).onFalse(new InstantCommand(m_endEffector::off));
    
    m_driver.back().and(m_driver.y()).whileTrue(drivetrain.sysIdDynamic(Direction.kForward));
    m_driver.back().and(m_driver.x()).whileTrue(drivetrain.sysIdDynamic(Direction.kReverse));
    m_driver.start().and(m_driver.y()).whileTrue(drivetrain.sysIdQuasistatic(Direction.kForward));
    m_driver.start().and(m_driver.x()).whileTrue(drivetrain.sysIdQuasistatic(Direction.kReverse));

    // Driver Controller Binding  s

    // Note that X is defined as forward according to WPILib convention,
        // and Y is defined as to the left according to WPILib convention.
        drivetrain.setDefaultCommand(
            // Drivetrain will execute this command periodically
            drivetrain.applyRequest(() ->
                drive.withVelocityX(m_driver.getLeftY() * MaxSpeed) // Drive forward with negative Y (forward)
                    .withVelocityY(m_driver.getLeftX() * MaxSpeed) // Drive left with negative X (left)
                    .withRotationalRate(-m_driver.getRightX() * MaxAngularRate) // Drive counterclockwise with negative X (left)
            )
        );
    // Left joystick : Drive Backward
  }

  /**
   * Use this to pass the autonomous command to the main {@link Robot} class.
   *
   * @return the command to run in autonomous
   */
  public Command getAutonomousCommand() {

        System.out.println("getAutonomousCommand");
        return autoChooser.getSelected();
    }
}
