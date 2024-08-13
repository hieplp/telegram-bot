import React from "react";
import PathConst from "@/shared/constants/PathConst";

const DashboardIcon = <i className="bx bx-home side-menu__icon"></i>

const ErrorIcon = <i className="bx bx-error side-menu__icon"></i>

const NestedmenuIcon = <i className="bx bx-layer side-menu__icon"></i>

const ProxyIcon = <i className="bx bx-network-chart side-menu__icon"></i>

const TruckIcon = <i className="bx bxs-truck side-menu__icon"></i>

const StoreIcon = <i className="bx bx-store-alt side-menu__icon"></i>

const GroupIcon = <i className="bx bx-group side-menu__icon"></i>

const UserIcon = <i className="bx bx-user side-menu__icon"></i>

const GameIcon = <i className="bx bx-game side-menu__icon"></i>

const badge = <span
  className="badge !bg-warning/10 !text-warning !py-[0.25rem] !px-[0.45rem] !text-[0.75em] ms-2">12</span>

export const MenuItems: any = [
  {
    menuTitle: "MAIN",
  },

  {
    icon: DashboardIcon, badgetxt: badge, title: 'Dashboards', type: "sub", active: false, children: []
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  {
    menuTitle: "Profile",
  },
  {
    icon: UserIcon,
    title: "Profile",
    type: "sub",
    active: false,
    selected: false,
    children: [
      {
        path: PathConst.PROFILE.LIST,
        type: "link",
        active: false,
        selected: false,
        title: "Profiles List"
      },
      {
        path: PathConst.PROFILE.CREATE,
        type: "link",
        active: false,
        selected: false,
        title: "Create Profile"
      },
      {
        path: PathConst.PROFILE.BULK_CREATE,
        type: "link",
        active: false,
        selected: false,
        title: "Create Bulk Profiles"
      }
    ]
  },
  {
    icon: GroupIcon,
    title: "Group",
    type: "sub",
    active: false,
    selected: false,
    children: [
      {
        path: PathConst.PROFILE_GROUP.LIST,
        type: "link",
        active: false,
        selected: false,
        title: "Groups List"
      },
      {
        path: PathConst.PROFILE_GROUP.CREATE,
        type: "link",
        active: false,
        selected: false,
        title: "Create Group"
      }
    ]
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  {
    menuTitle: "Game",
  },
  {
    icon: GameIcon,
    title: "Game",
    type: "sub",
    active: false,
    selected: false,
    children: [
      {
        path: PathConst.GAME.LIST,
        type: "link",
        active: false,
        selected: false,
        title: "Games List"
      },
      {
        path: PathConst.GAME.CREATE,
        type: "link",
        active: false,
        selected: false,
        title: "Create Game"
      }
    ]
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  {
    menuTitle: "Service",
  },
  {
    icon: ProxyIcon,
    title: "Proxy",
    type: "sub",
    active: false,
    selected: false,
    children: [
      {
        path: PathConst.PROXY.STATISTIC,
        type: "link",
        active: false,
        selected: false,
        title: "Statistic"
      },
      {
        path: PathConst.PROXY.LIST,
        type: "link",
        active: false,
        selected: false,
        title: "Proxies List"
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
      },
      {
        path: PathConst.PROXY.REPLACE,
        type: "link",
        active: false,
        selected: false,
        title: "Replace Proxies"
      }
    ]
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  {
    icon: TruckIcon,
    title: "Provider",
    type: "sub",
    active: false,
    selected: false,
    children: [
      {
        path: PathConst.PROVIDER.LIST,
        type: "link",
        active: false,
        selected: false,
        title: "Providers List"
      },
      {
        path: PathConst.PROVIDER.CREATE,
        type: "link",
        active: false,
        selected: false,
        title: "Create Provider"
      }
    ]
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  {
    icon: StoreIcon,
    title: "Shop",
    type: "sub",
    active: false,
    selected: false,
    children: [
      {
        path: PathConst.SHOP.LIST,
        type: "link",
        active: false,
        selected: false,
        title: "Shops List"
      },
      {
        path: PathConst.SHOP.CREATE,
        type: "link",
        active: false,
        selected: false,
        title: "Create Shop"
      }
    ]
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  {
    menuTitle: "Web app"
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
