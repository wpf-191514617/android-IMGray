package im.rightkinghts.ui.wallet;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;
import androidx.exifinterface.media.ExifInterface;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.bean.HuanHuiUploadFileResponseBean;
import com.bjz.comm.net.factory.ApiHuanHuiFactory;
import com.blankj.utilcode.util.ColorUtils;
import com.blankj.utilcode.util.GsonUtils;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.net.FileNameMap;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildConfig;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SendMessagesHelper;
import im.rightkinghts.messenger.VideoEditedInfo;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLApiModel2;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.PhotoAlbumPickerActivity;
import im.rightkinghts.ui.PhotoPickerActivity;
import im.rightkinghts.ui.PhotoViewer;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.recyclerview.OnItemClickListener;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.BottomDialog;
import im.rightkinghts.ui.dialogs.WalletSelect1LineDialog;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.decoration.DefaultItemDecoration;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.MryFrameLayout;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.helper.MryLayout;
import im.rightkinghts.ui.utils.number.NumberUtil;
import im.rightkinghts.ui.wallet.model.Constants;
import im.rightkinghts.ui.wallet.model.WalletPaymentBankCardBean;
import im.rightkinghts.ui.wallet.model.WalletWithdrawTemplateBean;
import im.rightkinghts.ui.wallet.utils.ExceptionUtils;
import im.rightkinghts.ui.wallet.utils.GlideUtil;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class WalletWithdrawAddNewAccountActivity extends BaseFragment {

    private static final String TAG = "WalletWithdrawAddNewAccountActivity";

    //新增提现账户信息
    public static final int TYPE_WITHDRAW_ADD_NEW = 0;
    //修改提现账户信息
    public static final int TYPE_WITHDRAW_MODIFY = 1;


    private MryEmptyView emptyView;
    private RecyclerListView rv;
    private ActionBarMenuItem doneMenu;
    private Adapter adapter;

    private WalletPaymentBankCardBean paymentBankCardBean;
    //模板列表
    private List<WalletWithdrawTemplateBean> templateData;

    private boolean isSelectPicture;
    private int selectGroupPosition = -1, selectChildPosition = -1;
    private String currentPicturePath;
    private Disposable uploadPictureDiaposable;

    private String supportId;
    private String templateId;


    public void setPaymentBankCardBean(WalletPaymentBankCardBean paymentBankCardBean) {
        this.paymentBankCardBean = paymentBankCardBean;
    }

    public WalletWithdrawAddNewAccountActivity() {
        super();
    }


    public WalletWithdrawAddNewAccountActivity(Bundle args) {
        super(args);
    }


    @Override
    public boolean onFragmentCreate() {
        if (getArguments() == null)
            return false;
        supportId = getArguments().getString("supportId", null);
        templateId = getArguments().getString("templateId", null);
        if (supportId == null || templateId == null || !NumberUtil.isNumber(supportId) || !NumberUtil.isNumber(templateId)) {
            return false;
        }

        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        FrameLayout frameLayout = new FrameLayout(context);
        ScrollView container = new ScrollView(context);
        frameLayout.addView(container, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        fragmentView = frameLayout;
        fragmentView.setBackgroundResource(R.color.window_background_gray);
        container.setFillViewport(true);
        initActionBar();
        initView(context);
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        // actionBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString(R.string.AddBankCardTitle));
        ActionBarMenu menu = actionBar.createMenu();
        doneMenu = menu.addItem(1, LocaleController.getString(R.string.Done));
        ((TextView) doneMenu.getContentView()).setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                super.onItemClick(id);
                if (id == -1) {
                    finishFragment();
                } else {
                    if (check(true)) {
                        startToUploadPictrues();
                    }
                }
            }
        });
    }

    @SuppressLint("RtlHardcoded")
    private void initView(Context context) {
        emptyView = new MryEmptyView(context);
        emptyView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        emptyView.attach((ViewGroup) fragmentView);
        LinearLayout cr = new LinearLayout(context);
        ((FrameLayout) fragmentView).addView(cr, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        cr.setOrientation(LinearLayout.VERTICAL);

        MryFrameLayout containerRv = new MryFrameLayout(context);
        cr.addView(containerRv, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        // containerRv.setRadiusAndShadow(AndroidUtilities.dp(16), MryLayout.HIDE_RADIUS_SIDE_BOTTOM, AndroidUtilities.dp(4), 1);
        // containerRv.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        rv = new RecyclerListView(context);
        containerRv.addView(rv, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT | Gravity.TOP));
        rv.addItemDecoration(new DefaultItemDecoration().setDividerColor(0x00000000).setDividerHeight(AndroidUtilities.dp(12)));
        rv.setItemAnimator(null);
        rv.setPadding(0, 0, 0, AndroidUtilities.dp(50));
        rv.setClipToPadding(false);
        rv.setLayoutManager(new LinearLayoutManager(context));
        rv.setOnItemClickListener((view, position) -> {
            // TODO: 5/18/22
        });
        adapter = new Adapter();
        rv.setAdapter(adapter);
        emptyView.showLoading();
    }

    @Override
    public void onResume() {
        super.onResume();
        AndroidUtilities.requestAdjustResize(getParentActivity(), classGuid);
    }

    @Override
    public void onPause() {
        super.onPause();
        AndroidUtilities.removeAdjustResize(getParentActivity(), classGuid);
    }

    /**
     * 获取模板信息
     */
    private void getTemplateData() {
        TLRPCWallet.TL_paymentTrans req = new TLRPCWallet.Builder()
                .setBusinessKey("get_withdraw_template")
                .addParam("templateId", Integer.parseInt(templateId))
                .build();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {
            if (isFinishing())
                return;
            if (error == null && response instanceof TLRPCWallet.TL_paymentTransResult) {
                TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                TLApiModel<WalletWithdrawTemplateBean> model = TLJsonResolve.parse(result.data, WalletWithdrawTemplateBean.class);
                if (model.isSuccess()) {
                    templateData = WalletWithdrawTemplateBean.recreateData(model.modelList, paymentBankCardBean);
                    AndroidUtilities.runOnUIThread(() -> {
                        if (adapter != null) {
                            adapter.notifyDataSetChanged();
                        }
                        if (emptyView != null) {
                            emptyView.showContent();
                        }
                    });
                } else {
                    AndroidUtilities.runOnUIThread(() -> {
                        if (emptyView != null) {
                            emptyView.showError(model.message);
                        }
                    });
                }
            } else {
                AndroidUtilities.runOnUIThread(() -> {
                    if (emptyView != null) {
                        emptyView.showError(WalletErrorUtil.getErrorDescription(error.text));
                    }
                });
            }
        }), classGuid);
    }

    private boolean check(boolean showToast) {
        if (isFinishing() || rv == null || adapter == null || templateData == null)
            return false;
        for (WalletWithdrawTemplateBean b : templateData) {
            if (b != null) {
                if (b.isTypeInputText()) {
                    if (TextUtils.isEmpty(b.getTextInput())) {
                        if (showToast) {
                            ToastUtils.show(b.getExplan());
                        }
                        return false;
                    }
                } else if (b.isTypeSelect()) {
                    if (b.getSelectDictItem() == null) {
                        if (showToast) {
                            ToastUtils.show(b.getExplan());
                        }
                        return false;
                    }
                } else if (b.isTypePicture()) {
                    if (b.getPictureArray() == null) {
                        if (showToast) {
                            ToastUtils.show(b.getExplan());
                        }
                        return false;
                    } else {
                        for (int i = 0; i < b.getPictureCount(); i++) {
                            if (!b.hasPictureDataInIndex(i, paymentBankCardBean == null)) {
                                if (showToast) {
                                    ToastUtils.show(b.getExplan());
                                }
                                return false;
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    private void changeNextButtonEnable() {
        if (doneMenu != null) {
            if (check(false)) {
                ((TextView) doneMenu.getContentView()).setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            } else {
                ((TextView) doneMenu.getContentView()).setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
            }
        }
    }

    private void startToUploadPictrues() {
        AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setCanCancel(true);
        progressDialog.setOnCancelListener(dialog -> {
            cancelUploadPicture();
            getConnectionsManager().cancelRequestsForGuid(classGuid);
        });
        showDialog(progressDialog);
        toUploadPictures();
    }

    private void toUploadPictures() {
        if (templateData == null || templateData.size() == 0)
            return;
        boolean allUploaded = true;
        for (int i = 0; i < templateData.size(); i++) {
            WalletWithdrawTemplateBean t = templateData.get(i);
            if (t != null) {
                if (t.isTypePicture()) {
                    if (t.getPictureArray() != null) {
                        for (int j = 0; j < t.getPictureArray().length; j++) {
                            WalletWithdrawTemplateBean.PictureBean pb = t.getPictureBeanIndex(j);
                            if (pb != null && pb.checkNeedToUploadPictureByIndex(paymentBankCardBean == null)) {
                                allUploaded = false;
                                toUploadPicture(i, j, pb.getPath());
                                break;
                            }
                        }
                    }
                }
            }
        }
        if (allUploaded) {
            addNewPaymentAccount();
        }
    }

    private void toUploadPicture(int groupPosition, int childPosition, String path) {
        File file = new File(path);
        if (!file.exists())
            return;
        RequestBody fileBody = RequestBody.create(MediaType.parse(guessMimeType(file.getName())), file);
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("type", "jpg")
                .addFormDataPart("file", file.getName(), fileBody)
                .build();
        Observable<HuanHuiUploadFileResponseBean> observable = ApiHuanHuiFactory.getInstance().getApiHuanHui().uploadFile("*/*", "gzip, deflate, br",
        requestBody);
        uploadPictureDiaposable = observable.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(res -> {
                    if (res != null) {
                        if (res.isSuccess()) {
                            if (adapter != null) {
                                WalletWithdrawTemplateBean item = adapter.getItem(groupPosition);
                                if (item != null) {
                                    item.setPictureUrl(childPosition, res.furl);
                                    toUploadPictures();
                                }
                            }
                        } else {
                            dismissCurrentDialog();
                            ToastUtils.show(LocaleController.getString(R.string.UploadPhotoFailTips));
                            FileLog.e(TAG, "toUploadPicture error :" + res.desc);
                        }
                    }
                }, e -> {
                    dismissCurrentDialog();
                    ToastUtils.show(LocaleController.getString(R.string.UploadPhotoFailTips));
                    FileLog.e(TAG, "toUploadPicture error", e);
                });
    }

    private boolean isBinding;

    private void addNewPaymentAccount() {
        if (templateData == null || templateData.size() == 0 || TextUtils.isEmpty(templateId) || TextUtils.isEmpty(supportId) || isBinding) {
            return;
        }
        isBinding = true;

        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_BANK_CARD_BIND);
        builder.addParam("userId", getUserConfig().getClientUserId());
        builder.addParam("templateId", templateId);
        builder.addParam("supportId", supportId);
        if (paymentBankCardBean != null) {
            builder.addParam("id", paymentBankCardBean.id);
        }

        String infoJson = WalletWithdrawTemplateBean.createInfoJson(templateData);
        builder.addParam("info", infoJson);

        TLRPCWallet.TL_paymentTrans req = builder.build();


        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (isFinishing()) return;
            isBinding = false;
            dismissCurrentDialog();
            if (error == null && response instanceof TLRPCWallet.TL_paymentTransResult) {
                TLApiModel2 model = GsonUtils.fromJson(((TLRPCWallet.TL_paymentTransResult) response).getData(), TLApiModel2.class);
                if (model.isSuccess()) {
                    getNotificationCenter().postNotificationName(NotificationCenter.bandCardNeedReload);
                    finishFragment();
                } else {
                    ExceptionUtils.handlePayChannelException(model.result_desc);
                }
            } else {
                ExceptionUtils.handlePayChannelException(error.text);
            }
        })), classGuid);
    }

    private void showSelectDictDialog(int position, List<WalletWithdrawTemplateBean.DictItemBean> data) {
        if (data == null) {
            data = new ArrayList<>();
        }
        WalletSelect1LineDialog<WalletWithdrawTemplateBean.DictItemBean> dialog =
                new WalletSelect1LineDialog<WalletWithdrawTemplateBean.DictItemBean>(getParentActivity()) {
            @Override
            public void onBindViewHolder(@NonNull RecyclerListView.SelectionAdapter adapter, @NonNull Holder1Line holder, int position,
                                         WalletWithdrawTemplateBean.DictItemBean item) {
                super.onBindViewHolder(adapter, holder, position, item);
                holder.setGone(holder.ivIcon, true);
                holder.setGone(holder.ivSelect, true);
                holder.setText(holder.tvTitle, item.getDictLabel());
            }
        };
        dialog.getRecyclerViewContainerView().setRadiusAndShadow(AndroidUtilities.dp(12), MryLayout.HIDE_RADIUS_SIDE_BOTTOM, 1, 1);
        dialog.setRvAutoHideWhenEmptyData(false).setRecyclerViewMinHeight(AndroidUtilities.dp(250));
        dialog.setShowConfirmButtonView(false)
                .setOnItemClickListener((OnItemClickListener<WalletWithdrawTemplateBean.DictItemBean>) (view, index, item) -> {
                    dialog.dismiss();
                    if (adapter != null) {
                        WalletWithdrawTemplateBean adapterItem = adapter.getItem(position);
                        if (adapterItem != null) {
                            adapterItem.setSelectIndex(index);
                        }
                        adapter.notifyItemChanged(position);
                    }
                })
                .setData(data);
        showDialog(dialog);
    }

    private void showSelectPictureByPathDialog(int groupPosition, int childposition) {
        if (getParentActivity() == null || adapter == null)
            return;
        WalletWithdrawTemplateBean item = adapter.getItem(groupPosition);
        if (item == null)
            return;
        boolean hasPic = item.getPictureArray() != null && item.hasPicturePathInIndex(childposition);
        BottomDialog dialog = new BottomDialog(getParentActivity());
        dialog.addDialogItem(new BottomDialog.NormalTextItem(0, LocaleController.getString("FromCamera", R.string.FromCamera), true));
        dialog.addDialogItem(new BottomDialog.NormalTextItem(1, LocaleController.getString("FromGallery", R.string.FromGallery), hasPic));
        if (hasPic) {
            BottomDialog.NormalTextItem delectItem = new BottomDialog.NormalTextItem(2, LocaleController.getString("Delete", R.string.Delete), false);
            delectItem.getContentTextView().setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText));
            dialog.addDialogItem(delectItem);
        }
        dialog.setOnItemClickListener((id, v) -> {
            dismissCurrentDialog();
            if (id != 2) {
                isSelectPicture = true;
                selectGroupPosition = groupPosition;
                selectChildPosition = childposition;
            }
            if (id == 0) {
                if (Build.VERSION.SDK_INT >= 23 && getParentActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    getParentActivity().requestPermissions(new String[]{Manifest.permission.CAMERA}, 11);
                    return;
                }
                openCamera();
            } else if (id == 1) {
                if (Build.VERSION.SDK_INT >= 23 && getParentActivity() != null) {
                    if (getParentActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                        getParentActivity().requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 10);
                        return;
                    }
                }
                toGallery();
            } else if (id == 2) {
                if (adapter != null) {
                    WalletWithdrawTemplateBean adapterItem = adapter.getItem(groupPosition);
                    if (adapterItem != null) {
                        adapterItem.setPicturePath(childposition, null);
                        adapter.notifyItemChanged(groupPosition);
                    }
                }
            }
        });
        showDialog(dialog);
    }

    private void toGallery() {
        PhotoAlbumPickerActivity fragment = new PhotoAlbumPickerActivity(2, false, false, null);
        fragment.setMaxSelectedPhotos(1, true);
        fragment.setDelegate(new PhotoAlbumPickerActivity.PhotoAlbumPickerActivityDelegate() {
            @Override
            public void didSelectPhotos(ArrayList<SendMessagesHelper.SendingMediaInfo> photos, boolean notify, int scheduleDate, boolean blnOriginalImg) {
                if (parentLayout != null && parentLayout.fragmentsStack != null && parentLayout.fragmentsStack.size() > 0) {
                    BaseFragment f = parentLayout.fragmentsStack.get(parentLayout.fragmentsStack.size() - 1);
                    if (f instanceof PhotoPickerActivity) {
                        f.finishFragment();
                    }
                }
                if (photos != null && photos.size() > 0) {
                    SendMessagesHelper.SendingMediaInfo info = photos.get(0);
                    if (info != null) {
                        showSelectPictureByPath(selectGroupPosition, selectChildPosition, info.path);
                    }
                    resetSelectPictureFlag();
                }
            }

            @Override
            public void startPhotoSelectActivity() {
                try {
                    Intent photoPickerIntent = new Intent(Intent.ACTION_GET_CONTENT);
                    photoPickerIntent.setType("image/*");
                    startActivityForResult(photoPickerIntent, 14);
                } catch (Exception e) {
                    FileLog.e(e);
                }
            }
        });
        presentFragment(fragment);
    }

    public void openCamera() {
        if (getParentActivity() == null)
            return;
        try {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File image = AndroidUtilities.generatePicturePath();
            if (image != null) {
                if (Build.VERSION.SDK_INT >= 24) {
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, FileProvider.getUriForFile(getParentActivity(), BuildConfig.APPLICATION_ID +
                            ".provider", image));
                    takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } else {
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(image));
                }
                currentPicturePath = image.getAbsolutePath();
            }
            startActivityForResult(takePictureIntent, 13);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private void showSelectPictureByPath(int selectGroupPosition, int selectChildPosition, String path) {
        if (adapter != null && selectGroupPosition >= 0 && selectChildPosition >= 0) {
            WalletWithdrawTemplateBean item = adapter.getItem(selectGroupPosition);
            if (item != null) {
                item.setPicturePath(selectChildPosition, path);
            }
            adapter.notifyItemChanged(selectGroupPosition);
            changeNextButtonEnable();
        }
    }

    private void resetSelectPictureFlag() {
        isSelectPicture = false;
        selectGroupPosition = -1;
        selectChildPosition = -1;
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode != 13 && requestCode != 14) {
                return;
            }
            String path;
            boolean isFromCamera = false;
            //camera
            if (requestCode == 13) {
                path = currentPicturePath;
                isFromCamera = true;
            }
            //gallery
            else {
                path = AndroidUtilities.getPath(data.getData());
            }
            if (path == null)
                return;
            PhotoViewer.getInstance().setParentActivity(getParentActivity());
            int orientation = 0;
            try {
                ExifInterface ei = new ExifInterface(path);
                int exif = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                switch (exif) {
                    case ExifInterface.ORIENTATION_ROTATE_90:
                        orientation = 90;
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_180:
                        orientation = 180;
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_270:
                        orientation = 270;
                        break;
                }
            } catch (Exception e) {
                FileLog.e(e);
            }
            final ArrayList<Object> arrayList = new ArrayList<>();
            final int selectGroupIndex = selectGroupPosition;
            final int selectChildIndex = selectChildPosition;
            arrayList.add(new MediaController.PhotoEntry(0, 0, 0, path, orientation, false));
            PhotoViewer.getInstance().setIsFcCrop(false);
            PhotoViewer.getInstance().setMaxSelectedPhotos(1, true);
            PhotoViewer.getInstance().openPhotoForSelect(arrayList, 0, PhotoViewer.SELECT_TYPE_WALLPAPER, new PhotoViewer.EmptyPhotoViewerProvider() {
                @Override
                public void sendButtonPressed(int index, VideoEditedInfo videoEditedInfo, boolean notify, int scheduleDate) {
                    showSelectPictureByPath(selectGroupIndex, selectChildIndex, path);
                }

                @Override
                public boolean allowCaption() {
                    return false;
                }

                @Override
                public boolean canScrollAway() {
                    return false;
                }

                @Override
                public boolean canCaptureMorePhotos() {
                    return false;
                }
            }, null);
            if (isFromCamera) {
                AndroidUtilities.addMediaToGallery(path);
                currentPicturePath = null;
            }
        }
        resetSelectPictureFlag();
    }

    @Override
    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResultFragment(requestCode, permissions, grantResults);
        //gally
        if (requestCode == 10) {
            boolean tag = true;
            for (int a : grantResults) {
                tag = a == PackageManager.PERMISSION_GRANTED;
                if (!tag) {
                    break;
                }
            }
            if (tag && isSelectPicture) {
                toGallery();
            } else {
                resetSelectPictureFlag();
            }
        }
        //camera
        else if (requestCode == 11) {
            if (grantResults != null && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                resetSelectPictureFlag();
            }
        }
    }

    @Override
    protected void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        super.onTransitionAnimationEnd(isOpen, backward);
        if (isOpen && !backward) {
            getTemplateData();
        }
    }

    private String guessMimeType(String path) {
        FileNameMap fileNameMap = URLConnection.getFileNameMap();
        String contentTypeFor = null;
        try {
            contentTypeFor = fileNameMap.getContentTypeFor(URLEncoder.encode(path, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        if (contentTypeFor == null) {
            contentTypeFor = "application/octet-stream";
        }
        return contentTypeFor;
    }

    private void cancelUploadPicture() {
        if (uploadPictureDiaposable != null && !uploadPictureDiaposable.isDisposed()) {
            uploadPictureDiaposable.dispose();
        }
    }

    @Override
    public void onFragmentDestroy() {
        cancelUploadPicture();
        if (rv != null) {
            rv.setLayoutManager(null);
            rv.setAdapter(null);
        }
        super.onFragmentDestroy();
        doneMenu = null;
        rv = null;
        if (adapter != null) {
            adapter.destroy();
            adapter = null;
        }
        paymentBankCardBean = null;
        if (templateData != null) {
            templateData.clear();
            templateData = null;
        }
    }


    private class Adapter extends RecyclerListView.SelectionAdapter {
        static final int VIEW_TYPE_INPUT_TEXT = 0;
        static final int VIEW_TYPE_SELECT = 1;
        static final int VIEW_TYPE_PICTURE = 2;
        private SparseArray<WatcherWrapper> watcherSparseArray;
        private SparseArray<PictureAdapter> pictureAdapterSparseArray;

        public Adapter() {
            watcherSparseArray = new SparseArray<>();
            pictureAdapterSparseArray = new SparseArray<>();
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            if (viewType == VIEW_TYPE_INPUT_TEXT) {
                view = LayoutInflater.from(getParentActivity()).inflate(R.layout.wallet_item_withdraw_add_way_type_input, parent, false);
            } else if (viewType == VIEW_TYPE_SELECT) {
                view = LayoutInflater.from(getParentActivity()).inflate(R.layout.wallet_item_withdraw_add_way_type_select, parent, false);
            } else if (viewType == VIEW_TYPE_PICTURE) {
                view = LayoutInflater.from(getParentActivity()).inflate(R.layout.wallet_item_withdraw_add_way_type_picture, parent, false);
                RecyclerListView rv = view.findViewById(R.id.rv);
                if (rv != null) {
                    rv.setLayoutManager(new GridLayoutManager(parent.getContext(), 2));
                    rv.addItemDecoration(new DefaultItemDecoration().setDividerColor(0).setDividerWidth(AndroidUtilities.dp(16)).setDividerHeight(AndroidUtilities.dp(16)));
                }
            } else {
                throw new IllegalArgumentException("Unsupport withdraw template type");
            }
            return new PageHolder(view, 0x00000000);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder1, int position) {
            final PageHolder holder = (PageHolder) holder1;
            final WalletWithdrawTemplateBean item = getItem(position);
            if (item == null)
                return;
            final int viewType = holder.getItemViewType();
            final MryTextView tvTitle = holder.itemView.findViewById(R.id.tvTitle);
            holder.setText(tvTitle, item.getDisplayName());
            if (VIEW_TYPE_INPUT_TEXT == viewType) {

                final MryEditText et = holder.itemView.findViewById(R.id.et);
                final ConstraintLayout container = holder.itemView.findViewById(R.id.container);

                holder.setOnClickListener(container, v -> {
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            et.setFocusable(true);
                            et.setFocusableInTouchMode(true);
                            et.requestFocus();
                            AndroidUtilities.showKeyboard(et);
                        }
                    });
                });

                if (item.getTextInput() == null) {
                    holder.setHint(et, item.getExplan());
                } else {
                    holder.setText(et, item.getTextInput());
                }
                if (et != null) {
                    WatcherWrapper watcherWrapper = watcherSparseArray.get(position);
                    if (watcherWrapper == null) {
                        watcherWrapper = new WatcherWrapper(et, new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                            }

                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {
                            }

                            @Override
                            public void afterTextChanged(Editable s) {
                                if (s == null)
                                    return;
                                item.setTextInput(s.toString());
                                changeNextButtonEnable();
                            }
                        });
                        watcherSparseArray.put(position, watcherWrapper);
                    }
                }
            }
            //
            else if (VIEW_TYPE_SELECT == viewType) {
                final MryTextView tvContent = holder.itemView.findViewById(R.id.tvContent);
                final ConstraintLayout container = holder.itemView.findViewById(R.id.container);
                holder.setOnClickListener(container, v -> showSelectDictDialog(position, item.getDictList()));
                if (item.getSelectDictItem() == null) {
                    holder.setHint(tvContent, item.getExplan());
                } else {
                    holder.setText(tvContent, item.getSelectDictItem().getDictLabel());
                }
                if (tvContent != null) {
                    WatcherWrapper watcherWrapper = watcherSparseArray.get(position);
                    if (watcherWrapper == null) {
                        watcherWrapper = new WatcherWrapper(tvContent, new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                            }

                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {
                            }

                            @Override
                            public void afterTextChanged(Editable s) {
                                if (s == null)
                                    return;
                                item.setTextInput(s.toString());
                                changeNextButtonEnable();
                            }
                        });
                        watcherSparseArray.put(position, watcherWrapper);
                    }
                }
            }
            //
            else if (VIEW_TYPE_PICTURE == viewType) {
                final RecyclerListView rv = holder.itemView.findViewById(R.id.rv);
                if (rv != null && !rv.isComputingLayout()) {
                    rv.setOnItemClickListener((view, childPosition) -> showSelectPictureByPathDialog(position, childPosition));
                    PictureAdapter adapter = pictureAdapterSparseArray.get(position);
                    if (adapter == null) {
                        adapter = new PictureAdapter(item.getPictureCount(), paymentBankCardBean == null);
                        adapter.data = item.getPictureArray();
                        rv.setAdapter(adapter);
                        pictureAdapterSparseArray.put(position, adapter);
                    } else {
                        adapter.data = item.getPictureArray();
                        adapter.notifyDataSetChanged();
                    }
                }
            }
        }

        @Override
        public void onViewAttachedToWindow(@NonNull RecyclerView.ViewHolder holder) {
            super.onViewAttachedToWindow(holder);
            if (VIEW_TYPE_INPUT_TEXT == holder.getItemViewType()) {
                WatcherWrapper watcherWrapper = watcherSparseArray.get(holder.getAdapterPosition());
                if (watcherWrapper != null) {
                    watcherWrapper.onResume();
                }
            }
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull RecyclerView.ViewHolder holder) {
            super.onViewDetachedFromWindow(holder);
            if (VIEW_TYPE_INPUT_TEXT == holder.getItemViewType()) {
                WatcherWrapper watcherWrapper = watcherSparseArray.get(holder.getAdapterPosition());
                if (watcherWrapper != null) {
                    watcherWrapper.onPasue();
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            WalletWithdrawTemplateBean item = getItem(position);
            if (item != null) {
                if (item.isTypeInputText()) {
                    return VIEW_TYPE_INPUT_TEXT;
                } else if (item.isTypeSelect()) {
                    return VIEW_TYPE_SELECT;
                } else if (item.isTypePicture()) {
                    return VIEW_TYPE_PICTURE;
                }
            }
            return VIEW_TYPE_INPUT_TEXT;
        }

        @Override
        public int getItemCount() {
            return templateData != null ? templateData.size() : 0;
        }

        @Nullable
        WalletWithdrawTemplateBean getItem(int position) {
            if (templateData != null && position >= 0 && position < templateData.size()) {
                return templateData.get(position);
            }
            return null;
        }

        void destroy() {
            if (watcherSparseArray != null) {
                watcherSparseArray.clear();
                watcherSparseArray = null;
            }
            if (pictureAdapterSparseArray != null) {
                pictureAdapterSparseArray.clear();
                pictureAdapterSparseArray = null;
            }
        }
    }


    public static class PictureAdapter extends RecyclerListView.SelectionAdapter {

        int count;
        WalletWithdrawTemplateBean.PictureBean[] data;
        boolean isAddNewAccount;

        public PictureAdapter(int count, boolean isAddNewAccount) {
            this.count = count;
            data = new WalletWithdrawTemplateBean.PictureBean[count];
            this.isAddNewAccount = isAddNewAccount;
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return true;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new PageHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.wallet_item_withdraw_add_way_type_picture_item, parent, false),
                    ColorUtils.getColor(R.color.window_background_gray));
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            final ImageView iv = holder.itemView.findViewById(R.id.iv);
            final ImageView ivAdd = holder.itemView.findViewById(R.id.ivAdd);
            if (iv != null) {
                WalletWithdrawTemplateBean.PictureBean item = getItem(position);
                if (item != null) {
                    if (isAddNewAccount) {
                        if (!TextUtils.isEmpty(item.getUrl())) {
                            GlideUtil.loadUrl(iv, item.getUrl(), 0, 0);
                        } else {
                            GlideUtil.loadUrl(iv, item.getPath(), 0, 0);
                        }
                    } else {
                        if (!TextUtils.isEmpty(item.getPath())) {
                            GlideUtil.loadUrl(iv, item.getPath(), 0, 0);
                        } else {
                            GlideUtil.loadUrl(iv, item.getOriginUrl(), 0, 0);
                        }
                    }
                } else {
                    iv.setImageResource(0);
                }
            }
        }

        @Override
        public int getItemCount() {
            return count;
        }

        @Nullable
        WalletWithdrawTemplateBean.PictureBean getItem(int position) {
            if (data != null && position >= 0 && position < data.length) {
                return data[position];
            }
            return null;
        }
    }


    private static class WatcherWrapper {
        WeakReference<TextView> tvW;
        TextWatcher watcher;
        private boolean isWatched;

        public WatcherWrapper(TextView tv, TextWatcher watcher) {
            this.tvW = new WeakReference<>(tv);
            this.watcher = watcher;
            onResume();
        }

        void onResume() {
            TextView tv = tvW.get();
            if (tv != null && watcher != null && !isWatched) {
                isWatched = true;
                tv.addTextChangedListener(watcher);
            }
        }

        void onPasue() {
            TextView tv = tvW.get();
            if (tv != null && watcher != null) {
                tv.removeTextChangedListener(watcher);
            }
            isWatched = false;
        }
    }

}
