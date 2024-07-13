import React from "react";
import PathConst from "@/shared/constants/PathConst";

const DashboardIcon = <i className="bx bx-home side-menu__icon"></i>

const ErrorIcon = <i className="bx bx-error side-menu__icon"></i>

const NestedmenuIcon = <i className="bx bx-layer side-menu__icon"></i>

const ProxyIcon = <i className="bx bx-network-chart side-menu__icon"></i>

const badge = <span
  className="badge !bg-warning/10 !text-warning !py-[0.25rem] !px-[0.45rem] !text-[0.75em] ms-2">12</span>

export const MenuItems: any = [
  {
    menutitle: "MAIN",
  },

  {
    icon: DashboardIcon, badgetxt: badge, title: 'Dashboards', type: "sub", active: false, children: [
      {path: "/components/dashboards/crm", type: "link", active: false, selected: false, title: "CRM"},

    ]
  },


  {
    menutitle: "Proxy",
  },

  {
    icon: ProxyIcon,
    title: "Proxy",
    type: "sub",
    active: false,
    selected: false,
    children: [
      {
        path: PathConst.PROXY.LIST,
        type: "link",
        active: false,
        selected: false,
        title: "Proxy List"
      },
      {
        path: PathConst.PROXY.CREATE,
        type: "link",
        active: false,
        selected: false,
        title: "Create Proxy"
      },
      {
        path: PathConst.PROXY.BULK_CREATE,
        type: "link",
        active: false,
        selected: false,
        title: "Create Bulk Proxies"
      }
    ]
  },

  {
    menutitle: "Web app"
  },
  {
    icon: NestedmenuIcon, title: "Nested Menu", type: "sub", active: false, selected: false, children: [

      {title: "Nested-1", path: "#!", type: "link", active: false, selected: false},

      {
        title: "Nested-2", type: "sub", active: false, selected: false, children: [

          {type: "link", path: "#!!", active: false, selected: false, title: "Nested-2-1"},
          {type: "link", path: "#", active: false, selected: false, title: "Nested-2-2"},
          {type: "link", path: "#", active: false, selected: false, title: "Nested-2-3"},

        ]
      },
    ]
  },

];
export default MenuItems
