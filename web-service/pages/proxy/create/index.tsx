import Seo from "@/shared/layout-components/seo/seo";
import React, {Fragment, useEffect, useMemo} from "react";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import LayoutConst from "@/shared/constants/LayoutConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import QuickAddForm from "@/pages/proxy/create/_components/QuickAddForm";
import CreateForm, {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import PathConst from "@/shared/constants/PathConst";
import ProxyType from "@/shared/constants/ProxyType";
import ProxyService from "@/services/proxy.service";
import {useRouter} from "next/router";
import ToastUtil from "@/shared/utils/toast.util";
import ShopService from "@/services/shop.service";
import {Option} from "@/shared/layout-components/input/u-select";
import ProxyLocation from "@/shared/constants/ProxyLocation";

const ProxyCreate = () => {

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

  const [shopOptions, setShopOptions] = React.useState<Option[]>([])

  const [loading, setLoading] = React.useState(false)

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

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

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleCreate = () => {
    setLoading(true);
    ProxyService.create(data)
      .then((data) => {
        ToastUtil.success("Proxy created successfully")
        // Redirect to proxy list
        router.push(PathConst.PROXY.LIST)
          .then(() => {
          })
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  return (
    <Fragment>
      <Seo title={"Create Proxy"}/>
      <PageHeader
        currentPage={"Create Proxy"}
        activePage={"Proxies"}
        mainPage={"Create Proxy"}
        activePageLink={PathConst.PROXY.LIST}
      />

      <QuickAddForm
        updateForm={(newProxy) => setData({
          ...data,
          ...newProxy
        })}
        disabled={loading}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Proxy
          </div>
        </div>

        <div className="box-body">
          <CreateForm
            data={data}
            setData={setData}
            disabled={loading}
            shopOptions={shopOptions}
            typeOptions={typeOptions}
            locationOptions={locationOptions}
          />
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Create Proxy"}
            onClick={handleCreate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>

      </FullWidthLayout>
    </Fragment>
  )
}

ProxyCreate.layout = LayoutConst.CONTENT

export default ProxyCreate
