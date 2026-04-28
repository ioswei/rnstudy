package com.sisyphe.framework.adapter;

import android.view.animation.DecelerateInterpolator;
import android.widget.Scroller;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Class intended to support snapping for a {@link RecyclerView}
 * The implementation will snap the center of the target child view to the center of
 * the attached {@link RecyclerView}.
 */
public class TranslationCycleSnapHelper extends RecyclerView.OnFlingListener {

    RecyclerView mRecyclerView;
    Scroller mGravityScroller;
    private boolean isSinglePageFling = false;

    /**
     * when the dataSet is extremely large
     * may keep calling itself because the accuracy of float
     */
    private boolean snapToCenter = false;

    private int offsetPosition = 0;

    // Handles the snap on scroll case.
    private final RecyclerView.OnScrollListener mScrollListener =
            new RecyclerView.OnScrollListener() {

                boolean mScrolled = false;

                @Override
                public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                    super.onScrollStateChanged(recyclerView, newState);

                    final TranslationCycleLayoutManager translationCycleLayoutManager =
                            (TranslationCycleLayoutManager) recyclerView.getLayoutManager();
                    final TranslationCycleLayoutManager.OnPageChangeListener onPageChangeListener =
                            translationCycleLayoutManager.onPageChangeListener;
                    if (onPageChangeListener != null) {
                        onPageChangeListener.onPageScrollStateChanged(newState);
                    }

                    if (newState == RecyclerView.SCROLL_STATE_IDLE && mScrolled) {
                        mScrolled = false;
                        if (!snapToCenter) {
                            snapToCenter = true;
                            snapToCenterView(translationCycleLayoutManager, onPageChangeListener);
                        } else {
                            snapToCenter = false;
                        }
                    }
                }

                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    if (dx != 0 || dy != 0) {
                        mScrolled = true;
                    }
                }
            };

    @Override
    public boolean onFling(int velocityX, int velocityY) {
        TranslationCycleLayoutManager translationCycleLayoutManager = (TranslationCycleLayoutManager) mRecyclerView.getLayoutManager();
        if (translationCycleLayoutManager == null) {
            return false;
        }
        RecyclerView.Adapter adapter = mRecyclerView.getAdapter();
        if (adapter == null) {
            return false;
        }

        if (!translationCycleLayoutManager.getInfinite() &&
                (translationCycleLayoutManager.mOffset == translationCycleLayoutManager.getMaxOffset()
                        || translationCycleLayoutManager.mOffset == translationCycleLayoutManager.getMinOffset())) {
            return false;
        }

        final int minFlingVelocity = mRecyclerView.getMinFlingVelocity();
        // 这里由于滑动惯性值太小,手动增加为原惯性的1.5倍
        mGravityScroller.fling(0, 0, (int) (velocityX * 1.5f), (int) (velocityY * 1.5f),
                Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE);
        if (translationCycleLayoutManager.mOrientation == TranslationCycleLayoutManager.VERTICAL
                && Math.abs(velocityY) > minFlingVelocity) {
            final int currentPosition = translationCycleLayoutManager.getCurrentPosition();
            offsetPosition = (int) (mGravityScroller.getFinalY() /
                    translationCycleLayoutManager.mInterval / translationCycleLayoutManager.getDistanceRatio());
            if (isSinglePageFling) {
                if (offsetPosition > 1) {
                    offsetPosition = 1;
                } else if (offsetPosition < -1) {
                    offsetPosition = -1;
                }
            }
            mRecyclerView.smoothScrollToPosition(translationCycleLayoutManager.getReverseLayout() ?
                    currentPosition - offsetPosition : currentPosition + offsetPosition);
            return true;
        } else if (translationCycleLayoutManager.mOrientation == TranslationCycleLayoutManager.HORIZONTAL
                && Math.abs(velocityX) > minFlingVelocity) {
            final int currentPosition = translationCycleLayoutManager.getCurrentPosition();
            offsetPosition = (int) (mGravityScroller.getFinalX() /
                    translationCycleLayoutManager.mInterval / translationCycleLayoutManager.getDistanceRatio());
            if (isSinglePageFling) {
                if (offsetPosition > 0.5) {
                    offsetPosition = 1;
                } else if (offsetPosition < -0.5) {
                    offsetPosition = -1;
                }
            }
            mRecyclerView.smoothScrollToPosition(translationCycleLayoutManager.getReverseLayout() ?
                    currentPosition - offsetPosition : currentPosition + offsetPosition);
            return true;
        }

        return true;
    }

    /**
     * Attaches the {@link TranslationCycleSnapHelper} to the provided RecyclerView, by calling
     * {@link RecyclerView#setOnFlingListener(RecyclerView.OnFlingListener)}.
     * You can call this method with {@code null} to detach it from the current RecyclerView.
     *
     * @param recyclerView The RecyclerView instance to which you want to add this helper or
     *                     {@code null} if you want to remove TranslationCycleSnapHelper from the current
     *                     RecyclerView.
     * @throws IllegalArgumentException if there is already a {@link RecyclerView.OnFlingListener}
     *                                  attached to the provided {@link RecyclerView}.
     */
    public void attachToRecyclerView(@Nullable RecyclerView recyclerView, boolean isSinglePageFling)
            throws IllegalStateException {
        if (mRecyclerView == recyclerView) {
            return; // nothing to do
        }
        if (mRecyclerView != null) {
            destroyCallbacks();
        }
        this.isSinglePageFling = isSinglePageFling;
        mRecyclerView = recyclerView;
        if (mRecyclerView != null) {
            final RecyclerView.LayoutManager layoutManager = mRecyclerView.getLayoutManager();
            if (!(layoutManager instanceof TranslationCycleLayoutManager)) return;

            setupCallbacks();
            mGravityScroller = new Scroller(mRecyclerView.getContext(),
                    new DecelerateInterpolator());

            snapToCenterView((TranslationCycleLayoutManager) layoutManager,
                    ((TranslationCycleLayoutManager) layoutManager).onPageChangeListener);
        }
    }

    void snapToCenterView(TranslationCycleLayoutManager translationCycleLayoutManager,
                          TranslationCycleLayoutManager.OnPageChangeListener listener) {
        final int delta = translationCycleLayoutManager.getOffsetToCenter();
        if (delta != 0) {
            if (translationCycleLayoutManager.getOrientation()
                    == TranslationCycleLayoutManager.VERTICAL) {
                mRecyclerView.smoothScrollBy(0, delta);
            } else {
                mRecyclerView.smoothScrollBy(delta, 0);
            }
            if (listener != null) {
                listener.onPageScroll(delta);
            }
        } else {
            // set it false to make smoothScrollToPosition keep trigger the listener
            snapToCenter = false;
        }

        if (listener != null) {
            listener.onPageSelected(translationCycleLayoutManager.getCurrentPosition());
        }
    }

    /**
     * Called when an instance of a {@link RecyclerView} is attached.
     */
    void setupCallbacks() throws IllegalStateException {
        if (mRecyclerView.getOnFlingListener() != null) {
//            throw new IllegalStateException("An instance of OnFlingListener already set.");
            return;
        }
        mRecyclerView.addOnScrollListener(mScrollListener);
        mRecyclerView.setOnFlingListener(this);
    }

    /**
     * Called when the instance of a {@link RecyclerView} is detached.
     */
    void destroyCallbacks() {
        mRecyclerView.removeOnScrollListener(mScrollListener);
        mRecyclerView.setOnFlingListener(null);
    }

    public int getOffsetPosition() {
        return offsetPosition;
    }
}