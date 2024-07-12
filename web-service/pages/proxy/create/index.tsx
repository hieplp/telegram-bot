import Seo from "@/shared/layout-components/seo/seo";
import React, {Fragment} from "react";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import LayoutConst from "@/shared/constants/LayoutConst";

const ProxyCreate = () => {
  return (
    <Fragment>
      <Seo title={"Create Proxy"}/>
      <PageHeader
        currentPage={"Create Proxy"}
        activePage={"Create Proxy"}
        mainPage={"Proxy"}
      />
    </Fragment>
  )
}

ProxyCreate.layout = LayoutConst.CONTENT

export default ProxyCreate
