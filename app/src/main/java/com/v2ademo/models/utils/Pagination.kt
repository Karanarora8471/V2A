
import android.util.Log
import androidx.recyclerview.widget.RecyclerView

fun RecyclerView.setPaginationListener(
    totalItems: () -> Int,
    loadedItems: () -> Int,
    onPaginate: () -> Unit
) {
    this.addOnScrollListener(object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            Log.d("Pagination", "Scrolled: dy=$dy")

            if (!recyclerView.canScrollVertically(1) && dy > 0) {
                if (totalItems() > loadedItems()) {
                    onPaginate()
                }
            }
        }
    })
}
