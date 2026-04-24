package cuchaz.enigma.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Iterator;

import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.PlainView;
import javax.swing.text.Segment;
import javax.swing.text.Utilities;

import de.sciss.syntaxpane.SyntaxDocument;
import de.sciss.syntaxpane.SyntaxStyle;
import de.sciss.syntaxpane.SyntaxStyles;
import de.sciss.syntaxpane.SyntaxView;
import de.sciss.syntaxpane.Token;
import de.sciss.syntaxpane.TokenType;
import de.sciss.syntaxpane.util.Configuration;

public class EnigmaSyntaxView extends PlainView {
	private final boolean singleColorSelect;
	private final int rightMarginColumn;
	private final Color rightMarginColor;
	private final SyntaxStyles styles;
	private final SyntaxStyle defaultStyle;

	public EnigmaSyntaxView(Element elem, Configuration config) {
		super(elem);
		this.singleColorSelect = config.getBoolean(SyntaxView.PROPERTY_SINGLE_COLOR_SELECT, false);
		this.rightMarginColumn = config.getInteger(SyntaxView.PROPERTY_RIGHT_MARGIN_COLUMN, 0);
		this.rightMarginColor = new Color(config.getInteger(SyntaxView.PROPERTY_RIGHT_MARGIN_COLOR, 0xff7777));
		this.styles = SyntaxStyles.read(config);
		this.defaultStyle = this.styles.getStyle(TokenType.DEFAULT);
	}

	@Override
	protected int drawUnselectedText(Graphics g, int x, int y, int p0, int p1) throws BadLocationException {
		if (g instanceof Graphics2D g2d) {
			return Math.round(drawUnselectedText(g2d, (float) x, (float) y, p0, p1));
		}

		return super.drawUnselectedText(g, x, y, p0, p1);
	}

	@Override
	protected float drawUnselectedText(Graphics2D g, float x, float y, int p0, int p1) throws BadLocationException {
		return drawSyntaxText(g, x, y, p0, p1);
	}

	@Override
	protected int drawSelectedText(Graphics g, int x, int y, int p0, int p1) throws BadLocationException {
		if (this.singleColorSelect) {
			return super.drawSelectedText(g, x, y, p0, p1);
		}

		return drawUnselectedText(g, x, y, p0, p1);
	}

	@Override
	protected float drawSelectedText(Graphics2D g, float x, float y, int p0, int p1) throws BadLocationException {
		if (this.singleColorSelect) {
			return super.drawSelectedText(g, x, y, p0, p1);
		}

		return drawUnselectedText(g, x, y, p0, p1);
	}

	private float drawSyntaxText(Graphics2D g, float x, float y, int p0, int p1) throws BadLocationException {
		SyntaxView.setRenderingHits(g);

		Font oldFont = g.getFont();
		Color oldColor = g.getColor();

		try {
			drawRightMargin(g, y);

			SyntaxDocument doc = (SyntaxDocument) getDocument();
			Segment segment = getLineBuffer();
			Iterator<Token> tokens = doc.getTokens(p0, p1);
			int pos = p0;

			while (tokens.hasNext()) {
				Token token = tokens.next();

				if (pos < token.start) {
					doc.getText(pos, token.start - pos, segment);
					x = drawText(this.defaultStyle, segment, x, y, g, this, pos);
				}

				int tokenStart = Math.max(token.start, p0);
				int tokenEnd = Math.min(token.end(), p1);

				if (tokenStart < tokenEnd) {
					doc.getText(tokenStart, tokenEnd - tokenStart, segment);
					x = drawText(this.styles.getStyle(token.type), segment, x, y, g, this, tokenStart);
				}

				pos = Math.max(pos, token.end());
			}

			if (pos < p1) {
				doc.getText(pos, p1 - pos, segment);
				x = drawText(this.defaultStyle, segment, x, y, g, this, pos);
			}

			return x;
		} finally {
			g.setFont(oldFont);
			g.setColor(oldColor);
		}
	}

	private void drawRightMargin(Graphics2D g, float y) {
		if (this.rightMarginColumn <= 0) {
			return;
		}

		FontMetrics metrics = g.getFontMetrics();
		int x = this.rightMarginColumn * metrics.charWidth('m');
		int height = metrics.getHeight();
		g.setColor(this.rightMarginColor);
		g.drawLine(x, Math.round(y), x, Math.round(y) - height);
	}

	private static float drawText(SyntaxStyle style, Segment segment, float x, float y, Graphics2D g, EnigmaSyntaxView view, int start) {
		int fontStyle = style.getFontStyle();
		Font baseFont = g.getFont();
		g.setFont(baseFont.deriveFont(fontStyle & (Font.BOLD | Font.ITALIC)));

		FontMetrics metrics = g.getFontMetrics();
		int ascent = metrics.getAscent();
		int height = ascent + metrics.getDescent();
		int backgroundX = Math.round(x - 1.0f);
		int backgroundY = Math.round(y - ascent);
		int backgroundWidth = Math.round(Utilities.getTabbedTextWidth(segment, metrics, 0, view, start) + 2.0f);

		if ((fontStyle & 16) != 0) {
			g.setColor(Color.decode("#EEEEEE"));
			g.fillRect(backgroundX, backgroundY, backgroundWidth, height);
		}

		g.setColor(style.getColor());
		x = Utilities.drawTabbedText(segment, x, y, g, view, start);

		if ((fontStyle & 8) != 0) {
			g.setColor(Color.RED);
			g.drawRect(backgroundX, backgroundY, backgroundWidth, height);
		}

		g.setFont(baseFont);
		return x;
	}
}
