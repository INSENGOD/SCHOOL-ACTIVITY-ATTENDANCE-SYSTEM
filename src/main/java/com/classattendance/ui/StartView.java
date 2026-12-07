package com.classattendance.ui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.Route;

/**
 * Spine placeholder at "/" so the blank app shows a page. Owned by the Lead Developer; the limbs decide when it
 * is replaced (for example by Limb 1's login redirect). It is not a limb view.
 */
@Route("")
public class StartView extends Div {

    public StartView() {
        add(new H1("School Activity Attendance System"),
                new Paragraph("Step 0 is running on in-memory stubs. No limbs are attached yet."));
    }
}
