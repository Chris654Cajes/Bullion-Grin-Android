package com.bulliongrin.app.ui.activities;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0016\u001a\u00020\u0017H\u0002J\u0012\u0010\u0018\u001a\u00020\u00172\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0014J\b\u0010\u001b\u001a\u00020\u0017H\u0002J\b\u0010\u001c\u001a\u00020\u0017H\u0002J\b\u0010\u001d\u001a\u00020\u0017H\u0002J\b\u0010\u001e\u001a\u00020\u0017H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082.\u00a2\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e\u00a2\u0006\u0004\n\u0002\u0010\fR\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u0004\u0018\u00010\u000bX\u0082\u000e\u00a2\u0006\u0004\n\u0002\u0010\fR\u001b\u0010\u0010\u001a\u00020\u00118BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0014\u0010\u0015\u001a\u0004\b\u0012\u0010\u0013\u00a8\u0006\u001f"}, d2 = {"Lcom/bulliongrin/app/ui/activities/RecordsActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "adapter", "Lcom/bulliongrin/app/ui/adapters/SavingsRecordAdapter;", "allRecords", "", "Lcom/bulliongrin/app/data/entity/SavingsRecord;", "binding", "Lcom/bulliongrin/app/databinding/ActivityRecordsBinding;", "dateRangeEnd", "", "Ljava/lang/Long;", "dateRangeLabel", "", "dateRangeStart", "viewModel", "Lcom/bulliongrin/app/viewmodel/SavingsViewModel;", "getViewModel", "()Lcom/bulliongrin/app/viewmodel/SavingsViewModel;", "viewModel$delegate", "Lkotlin/Lazy;", "applyFilters", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "setupDateFilter", "setupFilters", "setupObservers", "setupRecyclerView", "app_debug"})
public final class RecordsActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.bulliongrin.app.databinding.ActivityRecordsBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy viewModel$delegate = null;
    private com.bulliongrin.app.ui.adapters.SavingsRecordAdapter adapter;
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.bulliongrin.app.data.entity.SavingsRecord> allRecords;
    @org.jetbrains.annotations.Nullable()
    private java.lang.Long dateRangeStart;
    @org.jetbrains.annotations.Nullable()
    private java.lang.Long dateRangeEnd;
    @org.jetbrains.annotations.Nullable()
    private java.lang.String dateRangeLabel;
    
    public RecordsActivity() {
        super();
    }
    
    private final com.bulliongrin.app.viewmodel.SavingsViewModel getViewModel() {
        return null;
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void setupRecyclerView() {
    }
    
    private final void setupObservers() {
    }
    
    private final void setupFilters() {
    }
    
    private final void setupDateFilter() {
    }
    
    private final void applyFilters() {
    }
}