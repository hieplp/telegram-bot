import LayoutConst from "@/shared/constants/LayoutConst";
import React, {Fragment, useEffect, useState} from "react";
import Shop from "@/shared/types/shop.t";
import {useRouter} from "next/router";
import ShopService from "@/services/shop.service";
import ToastUtil from "@/shared/utils/toast.util";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import OverviewShop from "@/pages/shop/[shopId]/_components/OverviewShop";

const ShopDetail = () => {

  const [shop, setShop] = useState<Shop>();

  const [loading, setLoading] = useState<boolean>(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  const shopId = router.query.shopId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    if (!shopId) {
      return;
    }

    handleGetShop()
  }, [shopId]);

  const handleGetShop = () => {
    setLoading(true);
    ShopService.getShop(shopId)
      .then((response) => setShop(response))
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false));
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  return (
    <Fragment>
      <Seo title={"Shop"}/>
      <PageHeader
        currentPage={"Shop"}
        mainPage={"Shop"}
        activePage={"Shops"}
        activePageLink={PathConst.SHOP.LIST}
      />

      {shop && (
        <Fragment>
          <OverviewShop shop={shop}/>
        </Fragment>
      )}

    </Fragment>
  )

}

ShopDetail.layout = LayoutConst.CONTENT;

export default ShopDetail;
