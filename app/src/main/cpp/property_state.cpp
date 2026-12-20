#include "ds_state.h"

namespace ds {

std::unordered_map<std::string, std::string> g_props;
std::unordered_map<std::string, std::string> g_settings;
std::unordered_set<std::string> g_absent;

PropertyPresence ClassifyProperty(const char* name) {
    if (name == nullptr) return PropertyPresence::PASSTHROUGH;
    if (g_absent.find(name) != g_absent.end()) return PropertyPresence::ABSENT;
    if (g_props.find(name) != g_props.end()) return PropertyPresence::VALUE;
    return PropertyPresence::PASSTHROUGH;
}

bool LookupProperty(const char* name, std::string& out) {
    if (name == nullptr || g_absent.find(name) != g_absent.end()) return false;
    auto it = g_props.find(name);
    if (it == g_props.end()) return false;
    out = it->second;
    return true;
}

bool LookupSetting(const char* name, std::string& out) {
    if (name == nullptr) return false;
    auto it = g_settings.find(name);
    if (it == g_settings.end() || it->second.empty()) return false;
    out = it->second;
    return true;
}

bool IsVerboseLoggingEnabled() {
    auto it = g_settings.find("debug.verbose");
    return it != g_settings.end() && it->second == "1";
}

}  // namespace ds
