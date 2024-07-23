import LayoutConst from "@/shared/constants/LayoutConst";
import {useRouter} from "next/router";
import {Fragment, useEffect, useState} from "react";
import {Option} from "@/shared/layout-components/input/u-select";
import ProviderService from "@/services/provider.service";
import ShopService from "@/services/shop.service";
import ToastUtil from "@/shared/utils/toast.util";
import PathConst from "@/shared/constants/PathConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import CreateForm, {ShopFomData} from "@/pages/shop/create/_components/CreateForm";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";

const ShopUpdate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [data, setData] = useState<ShopFomData>({
    name: "",
    link: "",
    description: "",
    status: "",
  });

  const [loading, setLoading] = useState(false);

  const [shopLoaded, setShopLoaded] = useState(false);

  const [optionLoaded, setOptionLoaded] = useState(false);

  const [providersOptions, setProvidersOptions] = useState<Option[]>([]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  const shopId = router.query.shopId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    ProviderService.getAllProviders().then((data) => {
      setProvidersOptions(ProviderService.toOptions(data))
      setOptionLoaded(true);
    })
  }, [])

  useEffect(() => {
    if (!shopId || !optionLoaded) {
      return;
    }
    handleGetShop();
  }, [shopId, optionLoaded]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetShop = () => {
    setLoading(true);
    ShopService.getShop(shopId)
      .then((shop) => {
        setData({
          name: shop.name,
          link: shop.link,
          description: shop.description,
          status: shop.status,
          providerId: shop.provider?.providerId,
        });
        setShopLoaded(true);
      }).catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false));
  }

  const handleUpdate = () => {
    setLoading(true);
    ShopService.update(shopId, data)
      .then(() => {
        ToastUtil.success("Shop update successfully");
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false));
  }

  return (
    <Fragment>
      <Seo title={"Update Shop"}/>
      <PageHeader
        currentPage={"Update Shop"}
        activePage={"Shops"}
        mainPage={"Update Shop"}
        activePageLink={PathConst.SHOP.LIST}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Shop
          </div>
        </div>

        <div className="box-body">
          {shopLoaded && (
            <CreateForm
              data={data}
              setData={setData}
              disabled={loading}
              providersOptions={providersOptions}
            />
          )}
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Update"}
            onClick={handleUpdate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

ShopUpdate.layout = LayoutConst.CONTENT;

export default ShopUpdate;
