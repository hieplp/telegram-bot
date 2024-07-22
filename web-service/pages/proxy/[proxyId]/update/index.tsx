import LayoutConst from "@/shared/constants/LayoutConst";
import React, {Fragment, useEffect, useMemo} from "react";
import CreateForm, {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import ProxyType from "@/shared/constants/ProxyType";
import {Option} from "@/shared/layout-components/input/u-select";
import {useRouter} from "next/router";
import ProxyLocation from "@/shared/constants/ProxyLocation";
import ShopService from "@/services/shop.service";
import ProxyService from "@/services/proxy.service";
import ToastUtil from "@/shared/utils/toast.util";
import PathConst from "@/shared/constants/PathConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";

const ProxyUpdate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [data, setData] = React.useState<ProxyFomData>({
    host: "",
    port: 0,
    username: "",
    password: "",
    type: ProxyType.HTTP,
    createdAt: new Date(),
    expiredAt: new Date(),
    shopId: ""
  })

  const [shopOptions, setShopOptions] = React.useState<Option[]>([]);

  const [loading, setLoading] = React.useState(false);

  const [proxyLoaded, setProxyLoaded] = React.useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  const proxyId = router.query.proxyId as string

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const typeOptions = useMemo(() => {
    return Object.values(ProxyType).map((value) => ({value: value, label: value}))
  }, [])

  const locationOptions = useMemo(() => {
    return Object.values(ProxyLocation).map((value) => ({value: value, label: value}))
  }, [])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    ShopService.getAllShops().then((data) => setShopOptions(ShopService.toOptions(data)))
  }, [])

  useEffect(() => {
    if (!proxyId) {
      return;
    }
    handleGetProxy()
  }, [proxyId])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetProxy = () => {
    setLoading(true);
    ProxyService.getProxy(router.query.proxyId as string)
      .then((data) => {
        setData({
          host: data.host,
          port: data.port,
          username: data.username,
          password: data.password,
          type: data.type,
          status: data.status,
          createdAt: data.createdAt,
          expiredAt: data.expiredAt,
          shopId: data.shop?.shopId
        });
        setProxyLoaded(true);
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  const handleUpdate = () => {
    setLoading(true);
    ProxyService.update(proxyId, data)
      .then(() => ToastUtil.success("Proxy updated successfully"))
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  return (
    <Fragment>
      <Seo title={"Update Proxy"}/>
      <PageHeader
        currentPage={"Update Proxy"}
        activePage={"Proxies"}
        mainPage={"Update Proxy"}
        activePageLink={PathConst.PROXY.LIST}
      />
      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Proxy
          </div>
        </div>

        <div className="box-body">
          {proxyLoaded && (
            <CreateForm
              data={data}
              setData={setData}
              disabled={loading}
              shopOptions={shopOptions}
              typeOptions={typeOptions}
              locationOptions={locationOptions}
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

ProxyUpdate.layout = LayoutConst.CONTENT;

export default ProxyUpdate;
