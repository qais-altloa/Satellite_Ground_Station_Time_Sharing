package view;

import domain.Conflict;
import domain.Contact_Request;
import domain.Satellite;

import javax.swing.*;
import java.awt.*;

public class RejectionNotice extends JDialog {

    public RejectionNotice(Frame owner, Conflict conflict, Contact_Request losingRequest) {
        super(owner, "NSAC - Priority Decision", true);
        Satellite winner = conflict.getWinner();
        Satellite loser = conflict.getLoser();

        setLayout(new BorderLayout());
        add(UiStyle.header("NSAC / Mission Operations"), BorderLayout.NORTH);

        JPanel screen = UiStyle.screen();
        screen.add(UiStyle.resultHeading(UiStyle.Kind.WARNING, "Priority decision",
                "Mission operator " + losingRequest.getOperatorId() + ", request " + losingRequest.getRequestId()));
        screen.add(UiStyle.text(winner.getName() + " received the contested slot. Reason: "
                + conflict.getDecisionReason() + "."));
        screen.add(UiStyle.gap());

        JPanel card = UiStyle.card("Summary");
        card.add(UiStyle.row(losingRequest.getSatelliteId(), "Not allocated"));
        card.add(UiStyle.row(winner.getSatelliteId(), "Allocated"));
        screen.add(card);
        screen.add(UiStyle.gap());

        if (loser != null) {
            screen.add(UiStyle.notice(UiStyle.Kind.INFO, "Priority increased",
                    loser.getName() + "'s mission priority is now " + loser.getMissionPriority()
                            + ", so it is favoured in the next conflict."));
        }

        JButton back = UiStyle.primaryButton("Back to mission operations");
        back.addActionListener(e -> dispose());
        screen.add(UiStyle.buttonBar(back));

        add(UiStyle.scroll(screen), BorderLayout.CENTER);
        setSize(540, 470);
        setLocationRelativeTo(owner);
    }
}
