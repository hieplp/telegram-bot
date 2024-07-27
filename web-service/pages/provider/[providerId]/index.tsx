import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useState} from "react";
import Provider from "@/shared/types/provider.t";
import ProviderService from "@/services/provider.service";
import {useRouter} from "next/router";
import ToastUtil from "@/shared/utils/toast.util";
import OverviewProvider from "@/pages/provider/[providerId]/_components/OverviewProvider";
import ShopTableWidget from "@/pages/provider/[providerId]/_components/ShopTableWidget";

const ProviderDetail = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [provider, setProvider] = useState<Provider>()

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  const providerId = router.query.providerId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    handleGet();
  }, [providerId])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGet = () => {
    setLoading(true);
    ProviderService.getProvider(providerId)
      .then((provider) => setProvider(provider))
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false));
  }

  return (
    <Fragment>
      <Seo title={"Provider"}/>
      <PageHeader
        currentPage={"Provider"}
        activePage={"Providers"}
        mainPage={"Provider"}
        activePageLink={PathConst.PROVIDER.LIST}
      />


      {provider && (
        <Fragment>
          <OverviewProvider provider={provider}/>
          <ShopTableWidget providerId={providerId}/>
        </Fragment>
      )}


    </Fragment>
  )
}

ProviderDetail.layout = LayoutConst.CONTENT;

export default ProviderDetail;
