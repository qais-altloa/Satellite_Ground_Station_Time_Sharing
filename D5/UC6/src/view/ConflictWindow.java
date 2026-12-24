package view;

import controller.ConflictResolutionController;
import domain.Conflict;
import domain.Contact;
import domain.Contact_Request;
import domain.Satellite;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ConflictWindow extends JFrame {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final ConflictResolutionController controller;
    private final JPanel body = new JPanel(new BorderLayout());
    private final JButton startButton = UiStyle.primaryButton("Start conflict resolution");

    public ConflictWindow(ConflictResolutionController controller) {
        super("NSAC - Resolve Scheduling Conflict");
        this.controller = controller;
        setLayout(new BorderLayout());
        add(UiStyle.header("NSAC / Station Operations"), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        startButton.addActionListener(e -> onStart());
        showOpenConflicts();
        setSize(560, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void showOpenConflicts() {
        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.title("Station Operations"));
        screen.add(UiStyle.subtitle("Choose an open scheduling conflict to resolve."));

        List<Conflict> open;
        try {
            open = controller.listOpenConflicts();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
            open = java.util.Collections.emptyList();
        }

        JPanel card = UiStyle.card("Open conflicts (" + open.size() + ")");
        if (open.isEmpty()) {
            card.add(UiStyle.text("There are no open conflicts."));
        }
        for (Conflict c : open) {
            JPanel item = new JPanel(new BorderLayout(10, 0));
            item.setOpaque(false);
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            item.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            item.add(new JLabel("<html><b>Conflict " + c.getConflictId() + "</b><br>Detected "
                    + c.getDetectedAt().format(DATE) + " " + c.getDetectedAt().format(TIME) + "</html>"), BorderLayout.CENTER);
            JButton openButton = UiStyle.secondaryButton("Resolve  >");
            openButton.addActionListener(e -> openConflict(c.getConflictId()));
            item.add(openButton, BorderLayout.EAST);
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, item.getPreferredSize().height));
            card.add(item);
        }
        screen.add(card);
        setBody(screen);
    }

    private void openConflict(String conflictId) {
        try {
            showConflictScreen(controller.startConflictResolution(conflictId));
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void showConflictScreen(Conflict conflict) {
        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.title("Conflict Resolution"));
        screen.add(UiStyle.subtitle("Two contact requests compete for the same station window."));

        JPanel card = UiStyle.card("Conflict " + conflict.getConflictId());
        Contact window = conflict.getInvolvedRequests().get(0).getContact();
        card.add(UiStyle.row("Station", window.getStationId()));
        card.add(UiStyle.row("Date", window.getStartTime().format(DATE)));
        card.add(UiStyle.row("Window", window.getStartTime().format(TIME) + " - "
                + window.getEndTime().format(TIME) + " (" + window.getDurationMinutes() + " min)"));
        card.add(Box.createVerticalStrut(8));
        for (Contact_Request r : conflict.getInvolvedRequests()) {
            card.add(UiStyle.row(r.getSatelliteId() + "  (" + r.getRequestId() + ")",
                    "Operator " + r.getOperatorId() + ", min " + r.getMinContactDuration() + " min"));
            card.add(UiStyle.row("Submitted", r.getSubmittedAt().format(DATE) + " "
                    + r.getSubmittedAt().format(TIME)));
        }
        screen.add(card);
        screen.add(UiStyle.gap());

        screen.add(UiStyle.notice(UiStyle.Kind.INFO, "Resolution order",
                "1. Move one contact to a compatible, available ground station.<br>"
              + "2. If no station is free, propose a split to both mission operators.<br>"
              + "3. If the split is rejected or not possible, apply the mission-priority rule."));

        JButton back = UiStyle.secondaryButton("Back");
        back.addActionListener(e -> showOpenConflicts());
        screen.add(UiStyle.buttonBar(back, startButton));
        setBody(screen);
    }

    private void onStart() {
        try {
            if (controller.checkAlternativeStation()) {
                if (!controller.moveContact()) {
                    showError("The contact could not be moved.");
                    return;
                }
                showContactMoved(controller.finalizeResolution());
                return;
            }

            List<Contact> proposal = controller.proposeSplit();
            if (proposal.isEmpty()) {
                controller.applyPriorityRule();
                finishWithPriority("A split was not possible: half of the window is shorter than a mission's minimum contact duration.");
                return;
            }
            runSplitDecisions(proposal);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void runSplitDecisions(List<Contact> proposal) {
        List<Contact_Request> requests = controller.getCurrentConflict().getInvolvedRequests();

        SplitResponseWindow first = new SplitResponseWindow(this, proposal, requests,
                proposal.get(0).getRequestId(), false);
        first.setVisible(true);
        if (!first.isDecided()) {
            return;
        }
        if (!first.isAccepted()) {
            controller.processSplitDecisions(false, false);
            finishWithPriority("Mission operator " + first.getOperatorId() + " rejected the split.");
            return;
        }

        SplitResponseWindow second = new SplitResponseWindow(this, proposal, requests,
                proposal.get(1).getRequestId(), true);
        second.setVisible(true);
        if (!second.isDecided()) {
            return;
        }

        boolean splitSaved = controller.processSplitDecisions(true, second.isAccepted());
        if (splitSaved) {
            Conflict conflict = controller.finalizeResolution();
            SplitResponseWindow.showSplitScheduled(this, conflict);
            showSplitScheduled(conflict);
        } else {
            finishWithPriority("Mission operator " + second.getOperatorId() + " rejected the split.");
        }
    }

    private void finishWithPriority(String cause) {
        Conflict conflict = controller.finalizeResolution();
        Contact_Request loser = conflict.getLosingRequest();
        if (loser != null) {
            new RejectionNotice(this, conflict, loser).setVisible(true);
        }
        showPriorityDecision(conflict, cause);
    }

    private void showContactMoved(Conflict conflict) {
        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.resultHeading(UiStyle.Kind.SUCCESS, "Contact moved",
                "Conflict " + conflict.getConflictId() + " is resolved. Both missions keep their full duration."));
        JPanel card = UiStyle.card("Summary");
        for (Contact_Request r : conflict.getInvolvedRequests()) {
            Contact c = r.getContact();
            card.add(UiStyle.row(r.getSatelliteId(), "Station " + c.getStationId() + ", "
                    + c.getStartTime().format(TIME) + " - " + c.getEndTime().format(TIME)
                    + " (" + c.getDurationMinutes() + " min)"));
        }
        screen.add(card);
        screen.add(UiStyle.gap());
        screen.add(UiStyle.notice(UiStyle.Kind.INFO, "Compatible station found",
                controller.getSelectedStation() + " was free for the same window, so "
                        + controller.getRequestToMove().getSatelliteId() + " was moved there."));
        addBackButton(screen);
        setBody(screen);
    }

    private void showSplitScheduled(Conflict conflict) {
        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.resultHeading(UiStyle.Kind.SUCCESS, "Split scheduled",
                "Split confirmed. Conflict " + conflict.getConflictId() + " is closed."));
        JPanel card = UiStyle.card("Summary");
        addSplitRows(card, conflict);
        screen.add(card);
        addBackButton(screen);
        setBody(screen);
    }

    private void showPriorityDecision(Conflict conflict, String cause) {
        Satellite winner = conflict.getWinner();
        Contact_Request loser = conflict.getLosingRequest();

        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.resultHeading(UiStyle.Kind.WARNING, "Priority decision",
                winner.getName() + " received the slot. Reason: " + conflict.getDecisionReason() + "."));
        JPanel card = UiStyle.card("Summary");
        card.add(UiStyle.row("Slot given to", winner.getName() + " (priority " + winner.getMissionPriority() + ")"));
        if (loser != null) {
            card.add(UiStyle.row(loser.getSatelliteId(), "Not allocated"));
        }
        Contact slot = conflict.getResultingContacts().get(0);
        card.add(UiStyle.row("Window", "Station " + slot.getStationId() + ", "
                + slot.getStartTime().format(TIME) + " - " + slot.getEndTime().format(TIME)));
        screen.add(card);
        screen.add(UiStyle.gap());
        String text = cause;
        if (conflict.getLoser() != null) {
            text += "<br>" + conflict.getLoser().getName() + "'s mission priority was raised to "
                    + conflict.getLoser().getMissionPriority() + " for the next conflict.";
        }
        screen.add(UiStyle.notice(UiStyle.Kind.INFO, "Why this outcome", text));
        addBackButton(screen);
        setBody(screen);
    }

    static void addSplitRows(JPanel card, Conflict conflict) {
        for (Contact c : conflict.getResultingContacts()) {
            String satellite = c.getRequestId();
            for (Contact_Request r : conflict.getInvolvedRequests()) {
                if (r.getRequestId().equals(c.getRequestId())) {
                    satellite = r.getSatelliteId();
                }
            }
            card.add(UiStyle.row(satellite, c.getStartTime().format(TIME) + " - "
                    + c.getEndTime().format(TIME) + " (" + c.getDurationMinutes() + " min)"));
        }
        if (!conflict.getResultingContacts().isEmpty()) {
            Contact c = conflict.getResultingContacts().get(0);
            card.add(UiStyle.row("Station", c.getStationId() + ", " + c.getStartTime().format(DATE)));
        }
    }

    private void addBackButton(JPanel screen) {
        JButton back = UiStyle.primaryButton("Back to station operations");
        back.addActionListener(e -> showOpenConflicts());
        screen.add(UiStyle.buttonBar(back));
    }

    private void setBody(JComponent screen) {
        body.removeAll();
        body.add(UiStyle.scroll(screen), BorderLayout.CENTER);
        body.revalidate();
        body.repaint();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.WARNING_MESSAGE);
    }
}
