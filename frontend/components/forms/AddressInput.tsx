"use client";

import { useState, useEffect, useRef } from "react";
import { ControllerRenderProps } from "react-hook-form";
import { Input } from "@/components/ui/input";
import { Loader2 } from "lucide-react";
import debounce from "lodash.debounce";

type AddressInputProps = {
  field: ControllerRenderProps;
  placeholder: string;
  defaultValue?: string;
  readOnly?: boolean;
  label: string;
  error?: { message: string };
  required?: boolean;
  apiKey?: string;
} & React.InputHTMLAttributes<HTMLInputElement>;

type AddressSuggestion = {
  formatted: string;
  place_id: string;
};

const AddressInput = ({
  field,
  placeholder,
  defaultValue,
  readOnly = false,
  label,
  error,
  required,
  ...props
}: AddressInputProps) => {
  const [inputValue, setInputValue] = useState(field.value || "");
  const [suggestions, setSuggestions] = useState<AddressSuggestion[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const suggestionsRef = useRef<HTMLDivElement>(null);

  // Debounced function to fetch address suggestions
  const fetchSuggestions = debounce(async (query: string) => {
    if (!query || query.length < 3) {
      setSuggestions([]);
      return;
    }

    setIsLoading(true);
    try {
      const response = await fetch(
        `https://api.geoapify.com/v1/geocode/autocomplete?text=${encodeURIComponent(
          query
        )}&limit=5&apiKey=d00f6ac1b6074518b34017308e0ed136`
      );
      
      if (!response.ok) {
        throw new Error("Erreur lors de la récupération des suggestions");
      }
      
      const data = await response.json();
      
      if (data.features && data.features.length > 0) {
        const addressSuggestions = data.features.map((feature: any) => ({
          formatted: feature.properties.formatted,
          place_id: feature.properties.place_id,
        }));
        setSuggestions(addressSuggestions);
        setShowSuggestions(true);
      } else {
        setSuggestions([]);
      }
    } catch (error) {
      console.error("Erreur:", error);
      setSuggestions([]);
    } finally {
      setIsLoading(false);
    }
  }, 300);

  // Handle input change
  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value;
    setInputValue(value);
    field.onChange(value);
    
    if (value.length >= 3) {
      fetchSuggestions(value);
    } else {
      setSuggestions([]);
      setShowSuggestions(false);
    }
  };

  // Handle suggestion selection
  const handleSelectSuggestion = (suggestion: AddressSuggestion) => {
    setInputValue(suggestion.formatted);
    field.onChange(suggestion.formatted);
    setSuggestions([]);
    setShowSuggestions(false);
  };

  // Close suggestions when clicking outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (
        suggestionsRef.current &&
        !suggestionsRef.current.contains(event.target as Node)
      ) {
        setShowSuggestions(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  return (
    <div className="flex flex-col gap-2 relative">
      <label className="text-sm font-medium text-gray-700 dark:text-accent/95 flex items-center gap-1.5">
        {label}
        {required && <span className="font-medium text-red-500">*</span>}
      </label>
      <div className="relative">
        {/* @ts-ignore */}
        <Input
          {...field}
          {...props}
          value={inputValue}
          onChange={handleInputChange}
          onBlur={field.onBlur}
          name={field.name}
          ref={field.ref}
          placeholder={placeholder}
          defaultValue={defaultValue}
          readOnly={readOnly}
          className="bg-white dark:placeholder-gray-400 dark:bg-secondary/10 dark:text-white"
        />
        {isLoading && (
          <div className="absolute right-3 top-1/2 transform -translate-y-1/2">
            <Loader2 className="h-4 w-4 animate-spin text-gray-400" />
          </div>
        )}
      </div>
      
      {showSuggestions && suggestions.length > 0 && (
        <div 
          ref={suggestionsRef}
          className="absolute z-10 mt-16 w-full bg-white dark:bg-gray-800 shadow-lg rounded-md border border-gray-200 dark:border-gray-700 max-h-60 overflow-y-auto"
        >
          <ul className="py-1">
            {suggestions.map((suggestion) => (
              <li
                key={suggestion.place_id}
                className="px-4 py-2 hover:bg-gray-100 dark:hover:bg-gray-700 cursor-pointer text-sm"
                onClick={() => handleSelectSuggestion(suggestion)}
              >
                {suggestion.formatted}
              </li>
            ))}
          </ul>
        </div>
      )}
      
      {error?.message && (
        <span className="mt-1 text-xs font-medium text-red-500">
          {error?.message}
        </span>
      )}
    </div>
  );
};

export default AddressInput;
