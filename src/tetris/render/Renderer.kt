package tetris.render

import tetris.core.Board
import tetris.core.Piece
import tetris.core.PieceType

/**
 * Панель одного игрока: стакан + HUD (SCORE / LINES / LEVEL / NEXT / статус).
 * Одна и та же панель используется и в одиночном режиме, и как экран соперника.
 */
data class PlayerPanel(
    /** Подпись над стаканом (в квадратных скобках не нуждается — их добавит рендер). */
    val caption: String,
    val grid: Array<Array<PieceType?>>,
    val piece: Piece? = null,
    val ghost: Piece? = null,
    val nextType: PieceType? = null,
    val score: Int = 0,
    val lines: Int = 0,
    val level: Int = 1,
    /** В мультиплеере строка LEVEL не рисуется — как в макете из ТЗ. */
    val showLevel: Boolean = true,
    val gameOver: Boolean = false,
    val status: List<String> = emptyList()
)

/**
 * Собирает кадры по макетам из ТЗ.
 *
 * Геометрия одной панели: стакан 10x20 клеток по 2 символа + рамка = 22x22 символа,
 * справа через два пробела — колонка HUD шириной [HUD_WIDTH].
 */
class Renderer(private val theme: Theme) {

    companion object {
        const val CELL_COLUMNS = Board.WIDTH
        const val CELL_ROWS = Board.HEIGHT

        /** Клетка рисуется двумя символами, чтобы стакан был визуально квадратным. */
        const val CELL_CHARS = 2

        const val PANEL_WIDTH = CELL_COLUMNS * CELL_CHARS + 2
        const val PANEL_HEIGHT = CELL_ROWS + 2
        const val HUD_WIDTH = 13
        const val HUD_OFFSET = 2
        const val PANEL_GAP = 4
        const val SINGLE_INDENT = 2

        /** Строка подписи + панель. */
        const val FRAME_HEIGHT = PANEL_HEIGHT + 1

        fun frameWidth(panelCount: Int, indent: Int): Int {
            if (panelCount <= 0) return 0
            val panels = panelCount * (PANEL_WIDTH + HUD_OFFSET + HUD_WIDTH)
            return indent + panels + PANEL_GAP * (panelCount - 1)
        }
    }

    /** Одиночный режим: подпись [PLAYER NAME] и один стакан. */
    fun singlePlayer(panel: PlayerPanel): List<String> {
        val width = frameWidth(1, SINGLE_INDENT)
        val body = panelLines(panel)
        val lines = ArrayList<String>(FRAME_HEIGHT)
        lines.add(Ansi.padVisible(" ".repeat(SINGLE_INDENT) + caption(panel), width))
        for (line in body) lines.add(Ansi.padVisible(" ".repeat(SINGLE_INDENT) + line, width))
        return lines
    }

    /** Мультиплеер: два экрана встык с отступом [PANEL_GAP] между ними. */
    fun multiplayer(left: PlayerPanel, right: PlayerPanel): List<String> {
        val panels = listOf(left, right)
        val width = frameWidth(panels.size, 0)
        val bodies = panels.map { panelLines(it) }
        val blockWidth = PANEL_WIDTH + HUD_OFFSET + HUD_WIDTH

        val lines = ArrayList<String>(FRAME_HEIGHT)
        val title = panels.joinToString(" ".repeat(PANEL_GAP)) { panel ->
            Ansi.padVisible(Ansi.centerVisible(caption(panel), PANEL_WIDTH), blockWidth)
        }
        lines.add(Ansi.padVisible(title, width))

        for (row in 0 until PANEL_HEIGHT) {
            val builder = StringBuilder(width)
            panels.forEachIndexed { index, _ ->
                if (index > 0) builder.append(" ".repeat(PANEL_GAP))
                builder.append(bodies[index][row])
            }
            lines.add(Ansi.padVisible(builder.toString(), width))
        }
        return lines
    }

    /** Панель целиком: строки стакана, склеенные с колонкой HUD. */
    private fun panelLines(panel: PlayerPanel): List<String> {
        val board = boardLines(panel)
        val hud = hudLines(panel)
        return List(PANEL_HEIGHT) { row ->
            board[row] + " ".repeat(HUD_OFFSET) + hud[row]
        }
    }

    private fun caption(panel: PlayerPanel): String {
        val text = if (panel.caption.isEmpty()) "[PLAYER]" else "[${panel.caption}]"
        return theme.paint(text, theme.accent)
    }

    /** Стакан: рамка + клетки (фигура, её тень и уже уложенные блоки). */
    private fun boardLines(panel: PlayerPanel): List<String> {
        val horizontalBorder = theme.borderText("+" + "-".repeat(CELL_COLUMNS * CELL_CHARS) + "+")
        val verticalBorder = theme.borderText("|")

        val pieceCells = panel.piece
            ?.takeIf { !panel.gameOver }
            ?.visibleCells()
            ?.associateBy { it.x to it.y }
            .orEmpty()
        val ghostCells = if (panel.ghost != null && !panel.gameOver) {
            panel.ghost.visibleCells().associateBy { it.x to it.y }
        } else {
            emptyMap()
        }

        val lines = ArrayList<String>(PANEL_HEIGHT)
        lines.add(horizontalBorder)
        for (y in 0 until CELL_ROWS) {
            val row = StringBuilder(PANEL_WIDTH)
            row.append(verticalBorder)
            for (x in 0 until CELL_COLUMNS) {
                val position = x to y
                val activeType = panel.piece?.type
                val ghostType = panel.ghost?.type
                when {
                    activeType != null && pieceCells.containsKey(position) ->
                        row.append(theme.block(theme.colorOf(activeType)))

                    ghostType != null && ghostCells.containsKey(position) ->
                        row.append(theme.ghostCell())

                    else -> {
                        val stored = panel.grid.getOrNull(y)?.getOrNull(x)
                        row.append(
                            if (stored == null) theme.emptyCell() else theme.block(theme.colorOf(stored))
                        )
                    }
                }
            }
            row.append(verticalBorder)
            lines.add(row.toString())
        }
        lines.add(horizontalBorder)
        return lines
    }

    /** Правая колонка: SCORE / LINES / LEVEL / NEXT и служебные надписи. */
    private fun hudLines(panel: PlayerPanel): List<String> {
        val rows = MutableList(PANEL_HEIGHT) { "" }

        rows[1] = theme.paint(String.format("SCORE: %06d", panel.score), theme.text)
        if (panel.showLevel) {
            rows[3] = theme.paint(String.format("LINES: %06d", panel.lines), theme.text)
            rows[4] = theme.paint(String.format("LEVEL: %02d", panel.level), theme.text)
            rows[6] = theme.paint("NEXT:", theme.text)
            fillNextBox(rows, 7, panel.nextType)
            fillStatus(rows, 14, panel)
        } else {
            rows[2] = theme.paint(String.format("LINES: %06d", panel.lines), theme.text)
            rows[4] = theme.paint("NEXT:", theme.text)
            fillNextBox(rows, 5, panel.nextType)
            fillStatus(rows, 12, panel)
        }

        return rows.map { Ansi.padVisible(it, HUD_WIDTH) }
    }

    /** Окошко NEXT: рамка 10 символов и фигура шириной до 4 клеток внутри. */
    private fun fillNextBox(rows: MutableList<String>, topRow: Int, type: PieceType?) {
        val inner = 8
        val frame = theme.borderText("+" + "-".repeat(inner) + "+")
        val wall = theme.borderText("|")
        rows[topRow] = frame
        rows[topRow + 5] = frame
        for (row in 1..4) rows[topRow + row] = wall + " ".repeat(inner) + wall

        if (type == null) return

        val cells = type.cells(0)
        val minX = cells.minOf { it.x }
        val maxX = cells.maxOf { it.x }
        val minY = cells.minOf { it.y }
        val maxY = cells.maxOf { it.y }
        // Центрируем фигуру внутри квадрата 4x4.
        val offsetX = (4 - (maxX - minX + 1)) / 2
        val offsetY = (4 - (maxY - minY + 1)) / 2
        val occupied = cells
            .map { (it.x - minX + offsetX) to (it.y - minY + offsetY) }
            .toSet()

        for (row in 0 until 4) {
            val builder = StringBuilder()
            builder.append(wall)
            for (column in 0 until 4) {
                builder.append(
                    if (occupied.contains(column to row)) theme.block(theme.colorOf(type)) else "  "
                )
            }
            builder.append(wall)
            rows[topRow + row + 1] = builder.toString()
        }
    }

    private fun fillStatus(rows: MutableList<String>, startRow: Int, panel: PlayerPanel) {
        panel.status.forEachIndexed { index, text ->
            val row = startRow + index
            if (row >= rows.size) return
            // Обрезаем по ширине колонки, иначе поедет выравнивание соседней панели.
            val clipped = Ansi.strip(text).take(HUD_WIDTH)
            rows[row] = theme.paint(clipped, if (panel.gameOver) theme.warning else theme.accent)
        }
    }
}
