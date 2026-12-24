package view;

import domain.Conflict;
import domain.Contact;
import domain.Contact_Request;

import javax.swing.*;
import java.awt.*;
import java.time.Duration;
import java.util.List;

public class SplitResponseWindow extends JDialog {

    private final List<Contact> proposal;
    private final List<Contact_Request> requests;
    private final Contact_Request myRequest;
    private final boolean otherAlreadyAccepted;
    private final JPanel body = new JPanel(new BorderLayout());
    private boolean decided = false;
    private boolean accepted = false;

    public SplitResponseWindow(Frame owner, List<Contact> proposal, List<Contact_Request> requests,
                               String requestId, boolean otherAlreadyAccepted) {
        super(owner, "NSAC - Split Proposal", true);
        this.proposal = proposal;
        this.requests = requests;
        this.myRequest = findRequest(requests, requestId);
        this.otherAlreadyAccepted = otherAlreadyAccepted;
        setLayout(new BorderLayout());
        add(UiStyle.header("NSAC / Mission Operations"), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        showProposal();
        setSize(540, 600);
        setLocationRelativeTo(owner);
    }

    private void showProposal() {
        Contact first = proposal.get(0);
        Contact last = proposal.get(proposal.size() - 1);
        long total = Duration.between(first.getStartTime(), last.getEndTime()).toMinutes();

        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.title("Split Proposal"));
        screen.add(UiStyle.subtitle("Mission operator " + myRequest.getOperatorId()
                + ", request " + myRequest.getRequestId() + " (" + myRequest.getSatelliteId() + ")"));

        JPanel header = UiStyle.card("Contested window");
        header.add(UiStyle.row("Station", first.getStationId()));
        header.add(UiStyle.row("Date", first.getStartTime().format(ConflictWindow.DATE)));
        header.add(UiStyle.row("Total", total + " min"));
        screen.add(header);
        screen.add(UiStyle.gap());

        JPanel times = UiStyle.card("Proposed times");
        for (Contact part : proposal) {
            Contact_Request owner = findRequest(requests, part.getRequestId());
            String label = owner.getSatelliteId() + (owner == myRequest ? "  (your mission)" : "");
            times.add(UiStyle.row(label, part.getStartTime().format(ConflictWindow.TIME) + " - "
                    + part.getEndTime().format(ConflictWindow.TIME) + " (" + part.getDurationMinutes() + " min)"));
        }
        screen.add(times);
        screen.add(UiStyle.gap());

        screen.add(UiStyle.notice(UiStyle.Kind.WARNING, "Both operators must accept",
                "The split goes ahead only if both mission operators accept it. "
              + "Otherwise the mission-priority rule decides who gets the window."));

        JButton reject = UiStyle.secondaryButton("Reject split");
        JButton accept = UiStyle.primaryButton("Accept split");
        reject.addActionListener(e -> {
            decided = true;
            accepted = false;
            dispose();
        });
        accept.addActionListener(e -> {
            decided = true;
            accepted = true;
            if (otherAlreadyAccepted) {
                showDecisionReceived();
            } else {
                showDecisionRecorded();
            }
        });
        screen.add(UiStyle.buttonBar(reject, accept));
        setBody(screen);
    }

    private void showDecisionRecorded() {
        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.resultHeading(UiStyle.Kind.SUCCESS, "Split accepted", "Your decision was recorded."));
        JPanel card = UiStyle.card("Status");
        card.add(UiStyle.row("Your decision", "Accepted"));
        card.add(UiStyle.row("Other operator", "Pending"));
        screen.add(card);
        screen.add(UiStyle.gap());
        screen.add(UiStyle.notice(UiStyle.Kind.INFO, "Schedule unchanged",
                "The schedule stays the same until the second operator decides."));
        JButton back = UiStyle.primaryButton("Back to mission operations");
        back.addActionListener(e -> dispose());
        screen.add(UiStyle.buttonBar(back));
        setBody(screen);
    }

    private void showDecisionReceived() {
        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.resultHeading(UiStyle.Kind.SUCCESS, "Other operator accepted", "Your decision was recorded."));
        JPanel card = UiStyle.card("Status");
        card.add(UiStyle.row("Your decision", "Accepted"));
        card.add(UiStyle.row("Other operator", "Accepted"));
        screen.add(card);
        screen.add(UiStyle.gap());
        screen.add(UiStyle.notice(UiStyle.Kind.INFO, "Decision received",
                "Both operators accepted. The split will now be scheduled."));
        setBody(screen);
        Timer timer = new Timer(2000, e -> dispose());
        timer.setRepeats(false);
        timer.start();
    }

    public static void showSplitScheduled(Frame owner, Conflict conflict) {
        JDialog dialog = new JDialog(owner, "NSAC - Split Scheduled", true);
        dialog.setLayout(new BorderLayout());
        dialog.add(UiStyle.header("NSAC / Mission Operations"), BorderLayout.NORTH);

        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.resultHeading(UiStyle.Kind.SUCCESS, "Split scheduled", "Split confirmed."));
        JPanel card = UiStyle.card("Summary");
        ConflictWindow.addSplitRows(card, conflict);
        screen.add(card);
        JButton back = UiStyle.primaryButton("Back to mission operations");
        back.addActionListener(e -> dialog.dispose());
        screen.add(UiStyle.buttonBar(back));

        dialog.add(UiStyle.scroll(screen), BorderLayout.CENTER);
        dialog.setSize(540, 420);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static Contact_Request findRequest(List<Contact_Request> requests, String requestId) {
        for (Contact_Request r : requests) {
            if (r.getRequestId().equals(requestId)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Request " + requestId + " is not part of this conflict.");
    }

    private void setBody(JComponent screen) {
        body.removeAll();
        body.add(UiStyle.scroll(screen), BorderLayout.CENTER);
        body.revalidate();
        body.repaint();
    }

    public boolean isDecided() { return decided; }
    public boolean isAccepted() { return accepted; }
    public String getOperatorId() { return myRequest.getOperatorId(); }
}
