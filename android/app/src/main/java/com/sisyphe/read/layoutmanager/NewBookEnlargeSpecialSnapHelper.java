package com.sisyphe.read.layoutmanager;

import android.view.animation.DecelerateInterpolator;
import android.widget.Scroller;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;


/**
 * Class intended to support snapping for a {@link RecyclerView}
 * The implementation will snap the center of the target child view to the center of
 * the attached {@link RecyclerView}.
 */
public class NewBookEnlargeSpecialSnapHelper extends RecyclerView.OnFlingListener {

    RecyclerView mRecyclerView;
    Scroller mGravityScroller;
    private boolean isSinglePageFling = false;

    /**
     * when the dataSet is extremely large
     * may keep calling itself because the accuracy of float
     */
    private boolean snapToCenter = false;

    private int offsetPosition = 0;
    private int thresholdVal2Fling = 100;

    // Handles the snap on scroll case.
    private final RecyclerView.OnScrollListener mScrollListener =
            new RecyclerView.OnScrollListener() {

                boolean mScrolled = false;

                @Override
                public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                    super.onScrollStateChanged(recyclerView, newState);

                    final NewBookEnlargeSpecialLayoutManager galleryLayoutManager =
                            (NewBookEnlargeSpecialLayoutManager) recyclerView.getLayoutManager();
                    final NewBookEnlargeSpecialLayoutManager.OnPageChangeListener onPageChangeListener =
                            galleryLayoutManager.onPageChangeListener;
                    if (onPageChangeListener != null) {
                        onPageChangeListener.onPageScrollStateChanged(newState);
                    }

                    if (newState == RecyclerView.SCROLL_STATE_IDLE && mScrolled) {
                        mScrolled = false;
                        if (!snapToCenter) {
                            snapToCenter = true;
                            snapToCenterView(galleryLayoutManager, onPageChangeListener);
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
        NewBookEnlargeSpecialLayoutManager galleryLayoutManager = (NewBookEnlargeSpecialLayoutManager) mRecyclerView.getLayoutManager();
        if (galleryLayoutManager == null) {
            return false;
        }
        RecyclerView.Adapter adapter = mRecyclerView.getAdapter();
        if (adapter == null) {
            return false;
        }

        if (!galleryLayoutManager.getInfinite() &&
                (galleryLayoutManager.mOffset == galleryLayoutManager.getMaxOffset()
                        || galleryLayoutManager.mOffset == galleryLayoutManager.getMinOffset())) {
            return false;
        }

        //注意此值需要与GalleryLayoutManager中设置的moveSpeed相匹配
        float speed = galleryLayoutManager.getMoveSpeed();
        if (speed <= 0.5f) {
            /**
             * 滑动阀值，这个根据滑动速度处理，如果滑动速度为0.3f，那么该防止应在±1000比较合适
             */
            if (velocityX > thresholdVal2Fling) {
                velocityX = 5000;
            } else if (velocityX < -thresholdVal2Fling) {
                velocityX = -5000;
            }
        }

        final int minFlingVelocity = mRecyclerView.getMinFlingVelocity();
        mGravityScroller.fling(0, 0, velocityX, velocityY,
                Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE);

        if (galleryLayoutManager.mOrientation == NewBookEnlargeSpecialLayoutManager.VERTICAL
                && Math.abs(velocityY) > minFlingVelocity) {
            final int currentPosition = galleryLayoutManager.getCurrentPosition();
            offsetPosition = (int) (mGravityScroller.getFinalY() /
                    galleryLayoutManager.mInterval / galleryLayoutManager.getDistanceRatio());
            if (isSinglePageFling) {
                if (offsetPosition > 1) {
                    offsetPosition = 1;
                } else if (offsetPosition < -1) {
                    offsetPosition = -1;
                }
            }
            mRecyclerView.smoothScrollToPosition(galleryLayoutManager.getReverseLayout() ?
                    currentPosition - offsetPosition : currentPosition + offsetPosition);
            return true;
        } else if (galleryLayoutManager.mOrientation == NewBookEnlargeSpecialLayoutManager.HORIZONTAL
                && Math.abs(velocityX) > minFlingVelocity) {
            final int currentPosition = galleryLayoutManager.getCurrentPosition();
            offsetPosition = (int) (mGravityScroller.getFinalX() /
                    galleryLayoutManager.mInterval / galleryLayoutManager.getDistanceRatio());
            if (isSinglePageFling) {
                if (offsetPosition > 0.5f) {
                    offsetPosition = 1;
                } else if (offsetPosition < -0.5f) {
                    offsetPosition = -1;
                }
            }
            mRecyclerView.smoothScrollToPosition(galleryLayoutManager.getReverseLayout() ?
                    currentPosition - offsetPosition : currentPosition + offsetPosition);
            return true;
        }

        return true;
    }

    /**
     * Attaches the {@link NewBookEnlargeSpecialSnapHelper} to the provided RecyclerView, by calling
     * {@link RecyclerView#setOnFlingListener(RecyclerView.OnFlingListener)}.
     * You can call this method with {@code null} to detach it from the current RecyclerView.
     *
     * @param recyclerView The RecyclerView instance to which you want to add this helper or
     *                     {@code null} if you want to remove GallerySnapHelper from the current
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
            if (!(layoutManager instanceof NewBookEnlargeSpecialLayoutManager)) return;

            setupCallbacks();
            mGravityScroller = new Scroller(mRecyclerView.getContext(),
                    new DecelerateInterpolator());

            snapToCenterView((NewBookEnlargeSpecialLayoutManager) layoutManager,
                    ((NewBookEnlargeSpecialLayoutManager) layoutManager).onPageChangeListener);
        }
    }

    void snapToCenterView(NewBookEnlargeSpecialLayoutManager galleryLayoutManager,
                          NewBookEnlargeSpecialLayoutManager.OnPageChangeListener listener) {
        final int delta = galleryLayoutManager.getOffsetToCenter();
        if (delta != 0) {
            if (galleryLayoutManager.getOrientation()
                    == NewBookEnlargeSpecialLayoutManager.VERTICAL) {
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
            listener.onPageSelected(galleryLayoutManager.getCurrentPosition());
        }
    }

    /**
     * Called when an instance of a {@link RecyclerView} is attached.
     */
    void setupCallbacks() throws IllegalStateException {
        if (mRecyclerView.getOnFlingListener() != null) {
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