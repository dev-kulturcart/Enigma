/*******************************************************************************
* Copyright (c) 2015 Jeff Martin.
* All rights reserved. This program and the accompanying materials
* are made available under the terms of the GNU Lesser General Public
* License v3.0 which accompanies this distribution, and is available at
* http://www.gnu.org/licenses/lgpl.html
*
* <p>Contributors:
* Jeff Martin - initial API and implementation
******************************************************************************/

package cuchaz.enigma.gui.highlight;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.text.BadLocationException;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;

import cuchaz.enigma.gui.util.ScaleUtil;

public class BoxHighlightPainter implements Highlighter.HighlightPainter {
	private Color fillColor;
	private Color borderColor;

	protected BoxHighlightPainter(Color fillColor, Color borderColor) {
		this.fillColor = fillColor;
		this.borderColor = borderColor;
	}

	public static BoxHighlightPainter create(Color color, Color outline) {
		return new BoxHighlightPainter(color, outline);
	}

	public static Rectangle2D getBounds(JTextComponent text, int start, int end) {
		try {
			// determine the bounds of the text
			Rectangle2D startRect = text.modelToView2D(start);
			Rectangle2D endRect = text.modelToView2D(end);
			Rectangle2D bounds = startRect.createUnion(endRect);

			// adjust the box so it looks nice
			double x = bounds.getX() - ScaleUtil.scale(2);
			double y = bounds.getY() + ScaleUtil.scale(1);
			double width = bounds.getWidth() + ScaleUtil.scale(2);
			double height = bounds.getHeight() - ScaleUtil.scale(2);

			return new Rectangle2D.Double(x, y, width, height);
		} catch (BadLocationException ex) {
			// don't care... just return something
			return new Rectangle2D.Double(0, 0, 0, 0);
		}
	}

	@Override
	public void paint(Graphics g, int start, int end, Shape shape, JTextComponent text) {
		Rectangle2D bounds = getBounds(text, start, end);
		int arcSize = ScaleUtil.scale(4);
		Shape highlightShape = new RoundRectangle2D.Double(bounds.getX(), bounds.getY(), bounds.getWidth(), bounds.getHeight(), arcSize, arcSize);
		Graphics2D g2d = (Graphics2D) g;

		// fill the area
		if (this.fillColor != null) {
			g2d.setColor(this.fillColor);
			g2d.fill(highlightShape);
		}

		// draw a box around the area
		g2d.setColor(this.borderColor);
		g2d.draw(highlightShape);
	}
}
