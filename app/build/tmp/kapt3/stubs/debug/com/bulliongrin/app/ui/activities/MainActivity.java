package com.bulliongrin.app.ui.activities;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J \u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0010H\u0002J\u0010\u0010\u0012\u001a\u00020\f2\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0012\u0010\u0013\u001a\u00020\f2\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0014J\b\u0010\u0016\u001a\u00020\fH\u0014J\u0016\u0010\u0017\u001a\u00020\f2\f\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u001a0\u0019H\u0002J\b\u0010\u001b\u001a\u00020\fH\u0002J\b\u0010\u001c\u001a\u00020\fH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0005\u001a\u00020\u00068BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\t\u0010\n\u001a\u0004\b\u0007\u0010\b\u00a8\u0006\u001d"}, d2 = {"Lcom/bulliongrin/app/ui/activities/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/bulliongrin/app/databinding/ActivityMainBinding;", "viewModel", "Lcom/bulliongrin/app/viewmodel/SavingsViewModel;", "getViewModel", "()Lcom/bulliongrin/app/viewmodel/SavingsViewModel;", "viewModel$delegate", "Lkotlin/Lazy;", "animateQuestProgress", "", "progressBar", "Landroid/widget/ProgressBar;", "target", "", "index", "animateXpProgress", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onResume", "renderQuests", "records", "", "Lcom/bulliongrin/app/data/entity/SavingsRecord;", "setupListeners", "setupObservers", "app_debug"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.bulliongrin.app.databinding.ActivityMainBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy viewModel$delegate = null;
    
    public MainActivity() {
        super();
    }
    
    private final com.bulliongrin.app.viewmodel.SavingsViewModel getViewModel() {
        return null;
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    @java.lang.Override()
    protected void onResume() {
    }
    
    private final void setupObservers() {
    }
    
    /**
     * Slides the Wealth XP progress bar from its current value to [target], with a smooth ease-out.
     */
    private final void animateXpProgress(int target) {
    }
    
    private final void renderQuests(java.util.List<com.bulliongrin.app.data.entity.SavingsRecord> records) {
    }
    
    /**
     * Slides each quest card in and animates its progress bar up to the current value.
     */
    private final void animateQuestProgress(android.widget.ProgressBar progressBar, int target, int index) {
    }
    
    private final void setupListeners() {
    }
}