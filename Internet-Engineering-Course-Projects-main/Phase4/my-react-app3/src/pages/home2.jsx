import { useState, useEffect } from 'react';
import './../App.css';

function App() {
  const [searchType, setSearchType] = useState('Name');
  const [mobileSearchActive, setMobileSearchActive] = useState(false);
  const [mobileProfileActive, setMobileProfileActive] = useState(false);
  const [desktopProfileActive, setDesktopProfileActive] = useState(false);
  const [searchTypeDropdownActive, setSearchTypeDropdownActive] = useState(false);

  // Close dropdowns when clicking outside
  useEffect(() => {
    const handleClickOutside = () => {
      setMobileSearchActive(false);
      setMobileProfileActive(false);
      setDesktopProfileActive(false);
      setSearchTypeDropdownActive(false);
    };

    document.addEventListener('click', handleClickOutside);

    return () => {
      document.removeEventListener('click', handleClickOutside);
    };
  }, []);

  const toggleMobileSearch = (e) => {
    e.stopPropagation();
    setMobileSearchActive(!mobileSearchActive);
    setMobileProfileActive(false);
  };

  const toggleMobileProfile = (e) => {
    e.stopPropagation();
    setMobileProfileActive(!mobileProfileActive);
    setMobileSearchActive(false);
  };

  const toggleDesktopProfile = (e) => {
    e.stopPropagation();
    setDesktopProfileActive(!desktopProfileActive);
  };

  const toggleSearchTypeDropdown = (e) => {
    e.stopPropagation();
    setSearchTypeDropdownActive(!searchTypeDropdownActive);
  };

  const handleSearchTypeSelect = (type, e) => {
    e.stopPropagation();
    setSearchType(type);
    setSearchTypeDropdownActive(false);
  };

  const wallpapers = [
    { id: 1, title: "Sunset Glow", resolution: "1920 × 1080 px" },
    { id: 2, title: "Ocean Twilight", resolution: "1920 × 1080 px" },
    { id: 3, title: "Mountain Vista", resolution: "1920 × 1080 px" },
    { id: 4, title: "Lake Serenity", resolution: "1920 × 1080 px" },
    { id: 5, title: "Forest Dreams", resolution: "1920 × 1080 px" }
  ];

  return (
    <>
      {/* Mobile View */}
      <div className="md:hidden min-h-screen flex flex-col">
        {/* Header */}
        <header className="bg-white p-4 flex justify-between items-center shadow-sm sticky top-0 z-10">
          <div className="font-['Pacifico'] text-primary text-2xl">logo</div>
          <div className="flex items-center space-x-4">
            {/* Search Dropdown Trigger */}
            <div className="relative">
              <button
                onClick={toggleMobileSearch}
                className="w-10 h-10 flex items-center justify-center text-primary"
              >
                <i className="ri-search-line ri-lg"></i>
              </button>
              {/* Search Dropdown Content */}
              <div
                className={`search-dropdown right-0 w-64 p-3 rounded ${mobileSearchActive ? 'active' : ''}`}
              >
                <div className="relative">
                  <input
                    type="search"
                    placeholder="Search wallpapers..."
                    className="w-full p-2 pr-8 border-none bg-white rounded text-sm"
                  />
                  <button className="absolute right-2 top-1/2 transform -translate-y-1/2 text-gray-500">
                    <i className="ri-search-line"></i>
                  </button>
                </div>
                <div className="mt-2">
                  <p className="text-xs text-gray-500 mb-1">Recent searches</p>
                  <div className="flex flex-col space-y-1">
                    <a href="#" className="text-sm hover:text-primary">
                      Nature wallpapers
                    </a>
                    <a href="#" className="text-sm hover:text-primary">
                      Abstract art
                    </a>
                    <a href="#" className="text-sm hover:text-primary">
                      Minimalist design
                    </a>
                  </div>
                </div>
              </div>
            </div>
            {/* Profile Dropdown Trigger */}
            <div className="relative">
              <button
                onClick={toggleMobileProfile}
                className="w-10 h-10 flex items-center justify-center text-primary"
              >
                <i className="ri-user-line ri-lg"></i>
              </button>
              {/* Profile Dropdown Content */}
              <div
                className={`profile-dropdown right-0 w-48 py-2 rounded ${mobileProfileActive ? 'active' : ''}`}
              >
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  My Profile
                </a>
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  My Downloads
                </a>
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  Settings
                </a>
                <div className="border-t border-gray-200 my-1"></div>
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  Log Out
                </a>
              </div>
            </div>
          </div>
        </header>
        {/* Featured Content */}
        <div className="p-4">
          <div className="bg-secondary rounded-lg overflow-hidden shadow-sm">
            <div className="relative h-48 overflow-hidden">
              <img
                src="../Static/images/Picture.png"
                alt="bookshelves"
                className="w-full h-full object-cover object-top"
              />
            </div>
            <div className="p-4">
              <h2 className="text-lg font-semibold mb-2">Elegant Home Decor</h2>
              <p className="text-sm text-gray-600 mb-3">
                Transform your space with our collection of stylish and modern
                home decor wallpapers. Perfect for any room in your home.
              </p>
              <p className="text-xs text-gray-500 mb-3">
                Our carefully curated selection brings the beauty of interior
                design to your devices. Enjoy high-resolution images that showcase
                the finest in home aesthetics.
              </p>
              <p className="text-xs text-gray-500">
                These high-resolution wallpapers are perfect for desktops,
                tablets, and mobile phones. Each image is optimized for brilliant
                display on any screen.
              </p>
            </div>
          </div>
        </div>
        {/* Wallpaper List */}
        <div className="flex-1 p-4">
          <h3 className="text-lg font-semibold mb-3">New Releases</h3>
          <div className="space-y-4">
            {wallpapers.map((wallpaper) => (
              <div key={wallpaper.id} className="bg-white rounded-lg overflow-hidden shadow-sm">
                <div className="relative h-40 overflow-hidden">
                  <img
                    src="../Static/images/book-image.png"
                    alt={wallpaper.title}
                    className="w-full h-full object-cover object-top"
                  />
                </div>
                <div className="p-3">
                  <h4 className="font-medium">{wallpaper.title}</h4>
                  <p className="text-xs text-gray-500 mb-2">{wallpaper.resolution}</p>
                  <button className="download-btn w-full py-1.5 text-sm font-medium rounded-button whitespace-nowrap">
                    Download
                  </button>
                </div>
              </div>
            ))}
          </div>
          <h3 className="text-lg font-semibold mt-6 mb-3">Top Rated</h3>
          <div className="space-y-4">
            {wallpapers.slice(0, 2).map((wallpaper) => (
              <div key={`top-${wallpaper.id}`} className="bg-white rounded-lg overflow-hidden shadow-sm">
                <div className="relative h-40 overflow-hidden">
                  <img
                    src="../Static/images/book-image.png"
                    alt={wallpaper.title}
                    className="w-full h-full object-cover object-top"
                  />
                </div>
                <div className="p-3">
                  <h4 className="font-medium">{wallpaper.title}</h4>
                  <p className="text-xs text-gray-500 mb-2">{wallpaper.resolution}</p>
                  <button className="download-btn w-full py-1.5 text-sm font-medium rounded-button whitespace-nowrap">
                    Download
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
        {/* Footer */}
        <footer className="bg-primary text-white p-4 text-center text-xs">
          <p>© 2025 Wallpaper Gallery. All rights reserved.</p>
        </footer>
      </div>

      {/* Desktop View */}
      <div className="hidden md:block min-h-screen flex flex-col">
        {/* Header */}
        <header className="bg-white p-4 flex justify-between items-center shadow-sm sticky top-0 z-10">
          <div className="font-['Pacifico'] text-primary text-2xl">logo</div>
          <div className="flex-1 flex justify-center max-w-2xl mx-6">
            <div className="relative flex w-full">
              <div className="relative">
                <button
                  onClick={toggleSearchTypeDropdown}
                  className="h-10 px-4 flex items-center justify-between bg-gray-50 border-y border-l border-gray-200 rounded-l text-sm text-gray-600 hover:bg-gray-100 whitespace-nowrap"
                >
                  <span id="selected-type">{searchType}</span>
                  <i className="ri-arrow-down-s-line ml-2"></i>
                </button>
                <div
                  className={`${searchTypeDropdownActive ? '' : 'hidden'} absolute left-0 top-full mt-1 w-40 bg-white rounded shadow-lg border border-gray-200 py-1 z-20`}
                >
                  <button
                    onClick={(e) => handleSearchTypeSelect('Name', e)}
                    className="w-full px-4 py-2 text-left text-sm hover:bg-gray-50"
                  >
                    Name
                  </button>
                  <button
                    onClick={(e) => handleSearchTypeSelect('Author', e)}
                    className="w-full px-4 py-2 text-left text-sm hover:bg-gray-50"
                  >
                    Author
                  </button>
                  <button
                    onClick={(e) => handleSearchTypeSelect('Category', e)}
                    className="w-full px-4 py-2 text-left text-sm hover:bg-gray-50"
                  >
                    Category
                  </button>
                  <button
                    onClick={(e) => handleSearchTypeSelect('Tags', e)}
                    className="w-full px-4 py-2 text-left text-sm hover:bg-gray-50"
                  >
                    Tags
                  </button>
                </div>
              </div>
              <div className="flex-1 relative">
                <input
                  type="search"
                  placeholder="Search wallpapers..."
                  className="w-full h-10 pl-4 pr-10 border-y border-r border-gray-200 rounded-r text-sm focus:outline-none"
                />
                <button className="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-gray-600">
                  <i className="ri-search-line"></i>
                </button>
              </div>
            </div>
          </div>
          <div className="flex items-center space-x-6">
            {/* Profile Dropdown Trigger */}
            <div className="relative">
              <button
                onClick={toggleDesktopProfile}
                className="w-10 h-10 flex items-center justify-center text-primary"
              >
                <i className="ri-user-line ri-lg"></i>
              </button>
              {/* Profile Dropdown Content */}
              <div
                className={`profile-dropdown right-0 w-48 py-2 rounded ${desktopProfileActive ? 'active' : ''}`}
              >
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  My Profile
                </a>
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  My Downloads
                </a>
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  Favorites
                </a>
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  Settings
                </a>
                <div className="border-t border-gray-200 my-1"></div>
                <a href="#" className="block px-4 py-2 text-sm hover:bg-gray-100">
                  Log Out
                </a>
              </div>
            </div>
          </div>
        </header>
        {/* Main Content */}
        <main className="flex-1 max-w-7xl mx-auto p-6 w-full">
          {/* Banner Section */}
          <div className="relative bg-secondary rounded-lg overflow-hidden shadow-sm mb-8">
            <div className="flex items-center">
              <div className="w-1/2 p-8">
                <h1 className="text-2xl font-bold mb-4">
                  Welcome to Wallpaper Gallery
                </h1>
                <p className="text-gray-600 mb-4">
                  Discover and download high-quality wallpapers for your desktop
                  and mobile devices. Our collection is updated daily with the
                  finest selections.
                </p>
                <div className="border-l-4 border-primary pl-4 mb-4">
                  <p className="text-sm text-gray-500">
                    Carefully curated by our team of designers, each wallpaper is
                    optimized for brilliant display on any screen. Enhance your
                    digital experience with our stunning visuals.
                  </p>
                </div>
                <p className="text-sm text-gray-600 mb-4">
                  Today, you can download these beautiful high-resolution
                  wallpapers for free. Each image is carefully selected to bring
                  beauty and inspiration to your digital life.
                </p>
                <div className="flex items-center space-x-4">
                  <div className="flex items-center text-sm text-gray-500">
                    <i className="ri-download-line mr-1"></i>
                    <span>10,000+ downloads</span>
                  </div>
                  <div className="flex items-center text-sm text-gray-500">
                    <i className="ri-image-line mr-1"></i>
                    <span>500+ wallpapers</span>
                  </div>
                </div>
              </div>
              <div className="w-1/2 h-96 relative">
                <div className="absolute inset-0 flex items-center justify-center bg-gray-100">
                  <div className="text-3xl font-bold text-primary/30">1440 × 60</div>
                </div>
                <img
                  src="../Static/images/book-image.png"
                  alt="Featured Furniture"
                  className="w-full h-full object-cover object-top"
                />
              </div>
            </div>
          </div>
          {/* New Releases Section */}
          <div className="mb-10">
            <h2 className="text-xl font-semibold mb-4">New Releases</h2>
            <div className="grid grid-cols-5 gap-4">
              {wallpapers.map((wallpaper) => (
                <div key={`desktop-new-${wallpaper.id}`} className="bg-white rounded-lg overflow-hidden shadow-sm">
                  <div className="relative h-36 overflow-hidden">
                    <img
                      src="../Static/images/book-image.png"
                      alt={wallpaper.title}
                      className="w-full h-full object-cover object-top"
                    />
                  </div>
                  <div className="p-3">
                    <h4 className="font-medium">{wallpaper.title}</h4>
                    <p className="text-xs text-gray-500 mb-2">{wallpaper.resolution}</p>
                    <button className="download-btn w-full py-1.5 text-sm font-medium rounded-button whitespace-nowrap">
                      Download
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
          {/* Top Rated Section */}
          <div>
            <h2 className="text-xl font-semibold mb-4">Top Rated</h2>
            <div className="grid grid-cols-5 gap-4">
              {wallpapers.map((wallpaper) => (
                <div key={`desktop-top-${wallpaper.id}`} className="bg-white rounded-lg overflow-hidden shadow-sm">
                  <div className="relative h-36 overflow-hidden">
                    <img
                      src="../Static/images/book-image.png"
                      alt={wallpaper.title}
                      className="w-full h-full object-cover object-top"
                    />
                  </div>
                  <div className="p-3">
                    <h4 className="font-medium">{wallpaper.title}</h4>
                    <p className="text-xs text-gray-500 mb-2">{wallpaper.resolution}</p>
                    <button className="download-btn w-full py-1.5 text-sm font-medium rounded-button whitespace-nowrap">
                      Download
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </main>
        {/* Footer */}
        <footer className="bg-primary text-white p-4 text-center">
          <p>© 2025 Wallpaper Gallery. All rights reserved.</p>
        </footer>
      </div>
    </>
  );
}

export default App;