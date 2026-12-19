package tjTool.ui.widgets;

import arc.func.Cons;
import arc.scene.Element;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Table;

import static tjTool.world.LazyGetter.apply;

public class GridTable extends Table {
    public final int rowSize;

    public GridTable() {
        this(1);
    }

    public GridTable(int size) {
        super();
        rowSize = Math.max(size, 1);
    }

    public GridTable by(Cons<Table> cons) {
        cons.get(this);
        return this;
    }

    @Override
    public <T extends Element> Cell<T> add(T element) {
        return apply(super.add(element), cell -> {
            if (cells.size % rowSize == 0) cell.row();
        });
    }
}
